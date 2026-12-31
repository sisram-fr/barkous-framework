// Copyright (c) 2025-2026 sqidram. Licensed under the Apache License, Version 2.0 (see LICENSE).
package com.sqidram.example.grading.internal.persistence.entity;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Embeddable;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OrderColumn;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

/** The table of the grade sheets, one per student and term, and the table of their grades. */
@Entity
@Table(
        name = "grade_sheet",
        uniqueConstraints = @UniqueConstraint(columnNames = {"student_id", "term"}))
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
public class GradeSheetEntity {

    @Id private UUID id;

    @Column(name = "student_id", nullable = false)
    private UUID studentId;

    @Column(nullable = false, length = 7)
    private String term;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "grade", joinColumns = @JoinColumn(name = "grade_sheet_id"))
    @OrderColumn(name = "position")
    private List<GradeLine> grades = new ArrayList<>();

    /** One grade of the sheet. */
    @Embeddable
    @Getter
    @NoArgsConstructor(access = AccessLevel.PROTECTED)
    @AllArgsConstructor
    public static class GradeLine {

        @Column(name = "course_id", nullable = false)
        private Long courseId;

        @Column(nullable = false, precision = 4, scale = 2)
        private BigDecimal grade;
    }
}
