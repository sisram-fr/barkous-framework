// Copyright (c) 2025-2026 sqidram. Licensed under the Apache License, Version 2.0 (see LICENSE).
package com.sqidram.example.grading.domain.repository;

import com.sqidram.example.grading.domain.aggregate.GradeSheet;
import com.sqidram.example.grading.domain.valueobject.CourseId;
import com.sqidram.example.grading.domain.valueobject.Term;
import com.sqidram.example.student.domain.aggregate.StudentId;
import java.util.Optional;
import org.jmolecules.ddd.annotation.Repository;

/** All the grade sheets. The domain defines this port; the persistence adapter implements it. */
@Repository
public interface GradeSheetRepository {

    void save(GradeSheet sheet);

    Optional<GradeSheet> find(StudentId student, Term term);

    /** Whether any student has a grade in this course, in any term. */
    boolean anyGradeIn(CourseId course);
}
