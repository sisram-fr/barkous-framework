// Copyright (c) 2025-2026 sqidram. Licensed under the Apache License, Version 2.0 (see LICENSE).
package com.sqidram.example.grading.internal.application.service;

import com.sqidram.example.course.CourseDeletionCheck;
import com.sqidram.example.grading.domain.repository.GradeSheetRepository;
import com.sqidram.example.grading.domain.valueobject.CourseId;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Grading keeps a course while a student has a grade in it: report cards still need it. */
@Service
@Transactional(readOnly = true)
class GradedCourseDeletionCheck implements CourseDeletionCheck {

    private final GradeSheetRepository sheets;

    GradedCourseDeletionCheck(GradeSheetRepository sheets) {
        this.sheets = sheets;
    }

    @Override
    public Optional<String> reasonToKeep(long courseId) {
        return sheets.anyGradeIn(new CourseId(courseId))
                ? Optional.of("Students have grades in this course")
                : Optional.empty();
    }
}
