// Copyright (c) 2025-2026 sqidram. Licensed under the Apache License, Version 2.0 (see LICENSE).
package com.sqidram.example.grading.internal.persistence.repository;

import com.sqidram.barkousframework.data.BarkousRepository;
import com.sqidram.example.grading.internal.persistence.entity.GradeSheetEntity;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.Query;

public interface GradeSheetJpaRepository extends BarkousRepository<GradeSheetEntity, UUID> {

    Optional<GradeSheetEntity> findByStudentIdAndTerm(UUID studentId, String term);

    @Query(
            "select count(sheet) > 0 from GradeSheetEntity sheet join sheet.grades grade"
                    + " where grade.courseId = :courseId")
    boolean existsGradeInCourse(Long courseId);
}
