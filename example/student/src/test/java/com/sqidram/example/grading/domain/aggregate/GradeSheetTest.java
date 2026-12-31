// Copyright (c) 2025-2026 sqidram. Licensed under the Apache License, Version 2.0 (see LICENSE).
package com.sqidram.example.grading.domain.aggregate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.sqidram.barkousframework.kernel.error.DomainException;
import com.sqidram.example.grading.domain.event.GradeRecordedEvent;
import com.sqidram.example.grading.domain.valueobject.CourseId;
import com.sqidram.example.grading.domain.valueobject.Grade;
import com.sqidram.example.grading.domain.valueobject.Term;
import com.sqidram.example.student.domain.aggregate.StudentId;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class GradeSheetTest {

    private static final Instant NOW = Instant.parse("2026-11-02T08:00:00Z");
    private static final Clock CLOCK = Clock.fixed(NOW, ZoneOffset.UTC);
    private static final CourseId MATHS = new CourseId(1L);

    @Test
    void recordingAGradePublishesGradeRecorded() throws DomainException {
        StudentId student = new StudentId(UUID.randomUUID());
        GradeSheet sheet = GradeSheet.open(student, Term.of("2026-T2"));

        sheet.record(MATHS, Grade.of(new BigDecimal("15.5")), CLOCK);

        assertThat(sheet.gradesByCourse()).containsOnlyKeys(MATHS);
        assertThat(sheet.pullDomainEvents())
                .containsExactly(
                        new GradeRecordedEvent(
                                student, "2026-T2", MATHS, new BigDecimal("15.50"), NOW));
    }

    @Test
    void aCourseHasAtMostTenGradesPerTerm() throws DomainException {
        GradeSheet sheet = GradeSheet.open(new StudentId(UUID.randomUUID()), Term.of("2026-T1"));
        for (int i = 0; i < GradeSheet.MAX_GRADES_PER_COURSE; i++) {
            sheet.record(MATHS, Grade.of(BigDecimal.TEN), CLOCK);
        }

        assertThatThrownBy(() -> sheet.record(MATHS, Grade.of(BigDecimal.TEN), CLOCK))
                .isInstanceOf(DomainException.class)
                .hasMessageContaining("at most 10 grades");
    }

    @ParameterizedTest
    @ValueSource(strings = {"-0.5", "20.01", "12.345"})
    void aGradeIsBetweenZeroAndTwentyWithTwoDecimals(String value) {
        assertThatThrownBy(() -> Grade.of(new BigDecimal(value)))
                .isInstanceOf(DomainException.class);
    }

    @ParameterizedTest
    @ValueSource(strings = {"2026-T4", "2026", "26-T1", "T1"})
    void aTermIsWrittenLike2026T1(String text) {
        assertThatThrownBy(() -> Term.of(text)).isInstanceOf(DomainException.class);
    }

    @Test
    void aTermIsReadAndWrittenTheSameWay() throws DomainException {
        assertThat(Term.of(" 2026-T3 ")).hasToString("2026-T3");
    }
}
