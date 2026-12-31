// Copyright (c) 2025-2026 sqidram. Licensed under the Apache License, Version 2.0 (see LICENSE).
package com.sqidram.example.grading.internal.persistence.adapter;

import com.sqidram.barkousframework.kernel.error.AlertLevel;
import com.sqidram.barkousframework.kernel.error.DomainException;
import com.sqidram.barkousframework.kernel.error.ErrorMessage;
import com.sqidram.barkousframework.kernel.error.InfrastructureException;
import com.sqidram.example.grading.domain.aggregate.GradeSheet;
import com.sqidram.example.grading.domain.aggregate.GradeSheetId;
import com.sqidram.example.grading.domain.repository.GradeSheetRepository;
import com.sqidram.example.grading.domain.valueobject.CourseId;
import com.sqidram.example.grading.domain.valueobject.Grade;
import com.sqidram.example.grading.domain.valueobject.RecordedGrade;
import com.sqidram.example.grading.domain.valueobject.Term;
import com.sqidram.example.grading.internal.persistence.entity.GradeSheetEntity;
import com.sqidram.example.grading.internal.persistence.entity.GradeSheetEntity.GradeLine;
import com.sqidram.example.grading.internal.persistence.repository.GradeSheetJpaRepository;
import com.sqidram.example.student.domain.aggregate.StudentId;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.jmolecules.architecture.hexagonal.SecondaryAdapter;
import org.springframework.stereotype.Component;

/** Stores the {@link GradeSheet} aggregates in the grade_sheet and grade tables. */
@SecondaryAdapter
@Component
class GradeSheetRepositoryAdapter implements GradeSheetRepository {

    private final GradeSheetJpaRepository repository;

    GradeSheetRepositoryAdapter(GradeSheetJpaRepository repository) {
        this.repository = repository;
    }

    @Override
    public void save(GradeSheet sheet) {
        List<GradeLine> lines =
                sheet.getGrades().stream()
                        .map(recorded ->
                                new GradeLine(recorded.course().value(), recorded.grade().value()))
                        .toList();
        repository.save(
                new GradeSheetEntity(
                        sheet.getId().value(),
                        sheet.getStudent().value(),
                        sheet.getTerm().toString(),
                        new ArrayList<>(lines)));
    }

    @Override
    public Optional<GradeSheet> find(StudentId student, Term term) {
        return repository
                .findByStudentIdAndTerm(student.value(), term.toString())
                .map(GradeSheetRepositoryAdapter::toSheet);
    }

    @Override
    public boolean anyGradeIn(CourseId course) {
        return repository.existsGradeInCourse(course.value());
    }

    private static GradeSheet toSheet(GradeSheetEntity entity) {
        try {
            List<RecordedGrade> grades = new ArrayList<>();
            for (GradeLine line : entity.getGrades()) {
                grades.add(
                        new RecordedGrade(
                                new CourseId(line.getCourseId()), Grade.of(line.getGrade())));
            }
            return GradeSheet.restore(
                    new GradeSheetId(entity.getId()),
                    new StudentId(entity.getStudentId()),
                    Term.of(entity.getTerm()),
                    grades);
        } catch (DomainException exception) {
            throw new InfrastructureException(
                    new ErrorMessage(
                            "Stored grade sheet " + entity.getId() + " is invalid",
                            AlertLevel.ERROR));
        }
    }
}
