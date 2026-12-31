// Copyright (c) 2025-2026 sqidram. Licensed under the Apache License, Version 2.0 (see LICENSE).
package com.sqidram.example.grading.domain.service;

import com.sqidram.barkousframework.kernel.error.AlertLevel;
import com.sqidram.barkousframework.kernel.error.DomainException;
import com.sqidram.example.grading.domain.aggregate.GradeSheet;
import com.sqidram.example.grading.domain.valueobject.CourseId;
import com.sqidram.example.grading.domain.valueobject.CourseWeight;
import com.sqidram.example.grading.domain.valueobject.Grade;
import com.sqidram.example.grading.domain.valueobject.Mention;
import com.sqidram.example.grading.domain.valueobject.ReportCard;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.jmolecules.ddd.annotation.Service;

/**
 * Domain service: computes a report card. It needs a {@link GradeSheet} and the weight of the
 * courses, which come from another context: the calculation belongs to neither, so it lives here.
 *
 * <ul>
 *   <li>average of a course: the plain average of its grades;
 *   <li>average of the term: the course averages weighted by their credits;
 *   <li>averages are rounded half up to two decimals, at the end only.
 * </ul>
 *
 * <p>Plain Java: Barkous declares it as a bean because of the jMolecules {@code @Service}.
 */
@Service
public class ReportCardCalculationService {

    private static final int SCALE = 2;
    private static final int PRECISION = 10;

    /**
     * @param weights the weight of each graded course
     * @throws DomainException when the sheet has no grade, or a graded course has no weight
     */
    public ReportCard calculate(GradeSheet sheet, Collection<CourseWeight> weights)
            throws DomainException {
        Map<CourseId, List<Grade>> gradesByCourse = sheet.gradesByCourse();
        if (gradesByCourse.isEmpty()) {
            throw new DomainException(
                    "No grade yet for " + sheet.getTerm() + ": no report card", AlertLevel.ERROR);
        }
        Map<CourseId, CourseWeight> weightByCourse =
                weights.stream()
                        .collect(Collectors.toMap(CourseWeight::course, Function.identity()));

        List<ReportCard.Line> lines = new ArrayList<>();
        BigDecimal weightedSum = BigDecimal.ZERO;
        int totalCredits = 0;
        int earnedCredits = 0;
        for (Map.Entry<CourseId, List<Grade>> entry : gradesByCourse.entrySet()) {
            CourseWeight weight = weightByCourse.get(entry.getKey());
            if (weight == null) {
                throw new DomainException(
                        "The course " + entry.getKey() + " is not in the catalog any more",
                        AlertLevel.ERROR);
            }
            BigDecimal courseAverage = averageOf(entry.getValue());
            ReportCard.Line line =
                    new ReportCard.Line(
                            entry.getKey(),
                            weight.credits(),
                            entry.getValue(),
                            round(courseAverage));
            lines.add(line);
            weightedSum =
                    weightedSum.add(courseAverage.multiply(BigDecimal.valueOf(weight.credits())));
            totalCredits += weight.credits();
            earnedCredits += line.passed() ? weight.credits() : 0;
        }
        BigDecimal average =
                round(
                        weightedSum.divide(
                                BigDecimal.valueOf(totalCredits), PRECISION, RoundingMode.HALF_UP));
        return new ReportCard(
                sheet.getStudent(),
                sheet.getTerm(),
                lines,
                average,
                Mention.of(average),
                earnedCredits,
                totalCredits);
    }

    /** Kept with many decimals: rounding each course first would change the term average. */
    private static BigDecimal averageOf(List<Grade> grades) {
        BigDecimal sum = grades.stream().map(Grade::value).reduce(BigDecimal.ZERO, BigDecimal::add);
        return sum.divide(BigDecimal.valueOf(grades.size()), PRECISION, RoundingMode.HALF_UP);
    }

    private static BigDecimal round(BigDecimal value) {
        return value.setScale(SCALE, RoundingMode.HALF_UP);
    }
}
