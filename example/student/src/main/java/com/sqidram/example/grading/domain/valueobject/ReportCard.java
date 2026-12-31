// Copyright (c) 2025-2026 sqidram. Licensed under the Apache License, Version 2.0 (see LICENSE).
package com.sqidram.example.grading.domain.valueobject;

import com.sqidram.example.student.domain.aggregate.StudentId;
import java.math.BigDecimal;
import java.util.List;
import org.jmolecules.ddd.annotation.ValueObject;

/**
 * The report card of a student for a term: the average of each course, the average of the term
 * weighted by the credits, the mention, and the credits earned (courses with an average of 10 or
 * more).
 */
@ValueObject
public record ReportCard(
        StudentId student,
        Term term,
        List<Line> lines,
        BigDecimal average,
        Mention mention,
        int earnedCredits,
        int totalCredits) {

    public ReportCard {
        lines = List.copyOf(lines);
    }

    /** One course of the report card. */
    @ValueObject
    public record Line(CourseId course, int credits, List<Grade> grades, BigDecimal average) {

        public Line {
            grades = List.copyOf(grades);
        }

        /** The credits of the course are earned from an average of 10. */
        public boolean passed() {
            return average.compareTo(BigDecimal.TEN) >= 0;
        }
    }
}
