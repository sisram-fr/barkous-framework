// Copyright (c) 2025-2026 sqidram. Licensed under the Apache License, Version 2.0 (see LICENSE).
package com.sqidram.example.grading.domain.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.sqidram.barkousframework.kernel.error.DomainException;
import com.sqidram.example.grading.domain.aggregate.GradeSheet;
import com.sqidram.example.grading.domain.valueobject.CourseId;
import com.sqidram.example.grading.domain.valueobject.CourseWeight;
import com.sqidram.example.grading.domain.valueobject.Grade;
import com.sqidram.example.grading.domain.valueobject.Mention;
import com.sqidram.example.grading.domain.valueobject.ReportCard;
import com.sqidram.example.grading.domain.valueobject.Term;
import com.sqidram.example.student.domain.aggregate.StudentId;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;

/** The report card calculation, in plain Java: no Spring, no database. */
class ReportCardCalculationServiceTest {

    private static final Clock CLOCK =
            Clock.fixed(Instant.parse("2026-11-02T08:00:00Z"), ZoneOffset.UTC);
    private static final CourseId MATHS = new CourseId(1L);
    private static final CourseId HISTORY = new CourseId(2L);
    private static final CourseId ART = new CourseId(3L);

    private final ReportCardCalculationService calculator = new ReportCardCalculationService();

    private static GradeSheet sheetWith(Object... courseAndGrade) throws DomainException {
        GradeSheet sheet = GradeSheet.open(new StudentId(UUID.randomUUID()), Term.of("2026-T1"));
        for (int i = 0; i < courseAndGrade.length; i += 2) {
            sheet.record(
                    (CourseId) courseAndGrade[i],
                    Grade.of(new BigDecimal((String) courseAndGrade[i + 1])),
                    CLOCK);
        }
        return sheet;
    }

    private static List<CourseWeight> weights() {
        return List.of(
                new CourseWeight(MATHS, 6), new CourseWeight(HISTORY, 3), new CourseWeight(ART, 1));
    }

    @Test
    void theTermAverageIsWeightedByTheCredits() throws DomainException {
        // Maths: (12 + 16) / 2 = 14, 6 credits. History: 8, 3 credits.
        // Term: (14 * 6 + 8 * 3) / 9 = 108 / 9 = 12
        ReportCard card =
                calculator.calculate(sheetWith(MATHS, "12", MATHS, "16", HISTORY, "8"), weights());

        assertThat(card.lines())
                .extracting(ReportCard.Line::course, ReportCard.Line::average)
                .containsExactly(
                        org.assertj.core.groups.Tuple.tuple(MATHS, new BigDecimal("14.00")),
                        org.assertj.core.groups.Tuple.tuple(HISTORY, new BigDecimal("8.00")));
        assertThat(card.average()).isEqualByComparingTo("12");
        assertThat(card.mention()).isEqualTo(Mention.FAIRLY_GOOD);
    }

    @Test
    void onlyCoursesWithTenOrMoreEarnTheirCredits() throws DomainException {
        ReportCard card = calculator.calculate(sheetWith(MATHS, "10", HISTORY, "9.99"), weights());

        assertThat(card.earnedCredits()).isEqualTo(6);
        assertThat(card.totalCredits()).isEqualTo(9);
    }

    @Test
    void coursesWithoutGradesDoNotCount() throws DomainException {
        ReportCard card = calculator.calculate(sheetWith(ART, "18"), weights());

        assertThat(card.average()).isEqualByComparingTo("18");
        assertThat(card.totalCredits()).isEqualTo(1);
        assertThat(card.mention()).isEqualTo(Mention.VERY_GOOD);
    }

    @Test
    void averagesAreRoundedAtTheEndOnly() throws DomainException {
        // Maths: 31 / 3 = 10.333..., 6 credits. History: 10, 3 credits. Art: 10.005, 1 credit.
        // Exact: (62 + 30 + 10.005) / 10 = 10.2005 -> 10.20.
        ReportCard card =
                calculator.calculate(
                        sheetWith(
                                MATHS, "10", MATHS, "10", MATHS, "11", HISTORY, "10", ART, "10.01",
                                ART, "10"),
                        weights());

        assertThat(card.lines())
                .extracting(ReportCard.Line::average)
                .containsExactly(
                        new BigDecimal("10.33"), new BigDecimal("10.00"), new BigDecimal("10.01"));
        assertThat(card.average()).isEqualTo(new BigDecimal("10.20"));
    }

    @Test
    void noReportCardWithoutGrades() {
        assertThatThrownBy(() -> calculator.calculate(sheetWith(), weights()))
                .isInstanceOf(DomainException.class)
                .hasMessageContaining("No grade yet");
    }

    @Test
    void aGradedCourseMustStillBeInTheCatalog() {
        assertThatThrownBy(() ->
                        calculator.calculate(
                                sheetWith(MATHS, "12"), List.of(new CourseWeight(HISTORY, 3))))
                .isInstanceOf(DomainException.class)
                .hasMessageContaining("not in the catalog");
    }

    @Test
    void theMentionFollowsTheAverage() {
        assertThat(Mention.of(new BigDecimal("9.99"))).isEqualTo(Mention.FAILED);
        assertThat(Mention.of(new BigDecimal("10"))).isEqualTo(Mention.PASSED);
        assertThat(Mention.of(new BigDecimal("13.99"))).isEqualTo(Mention.FAIRLY_GOOD);
        assertThat(Mention.of(new BigDecimal("14"))).isEqualTo(Mention.GOOD);
        assertThat(Mention.of(new BigDecimal("20"))).isEqualTo(Mention.VERY_GOOD);
    }
}
