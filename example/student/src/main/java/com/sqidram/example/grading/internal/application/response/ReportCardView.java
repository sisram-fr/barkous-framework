// Copyright (c) 2025-2026 sqidram. Licensed under the Apache License, Version 2.0 (see LICENSE).
package com.sqidram.example.grading.internal.application.response;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;
import org.jmolecules.architecture.cqrs.QueryModel;

/** A report card as sent to clients, with the names of the student and of the courses. */
@QueryModel
public record ReportCardView(
        UUID studentId,
        String studentName,
        String term,
        List<Line> courses,
        BigDecimal average,
        String mention,
        int earnedCredits,
        int totalCredits) {

    /** One course of the report card. */
    public record Line(
            long courseId,
            String code,
            String title,
            int credits,
            List<BigDecimal> grades,
            BigDecimal average,
            boolean passed) {}
}
