// Copyright (c) 2025-2026 sqidram. Licensed under the Apache License, Version 2.0 (see LICENSE).
package com.sqidram.example.grading.internal.application.command;

import com.sqidram.barkousframework.kernel.cqrs.CommandHandler;
import com.sqidram.barkousframework.kernel.ddd.DomainEventPublisher;
import com.sqidram.barkousframework.kernel.error.DomainException;
import com.sqidram.barkousframework.kernel.error.NotFoundException;
import com.sqidram.example.course.CourseCatalog;
import com.sqidram.example.grading.domain.aggregate.GradeSheet;
import com.sqidram.example.grading.domain.repository.GradeSheetRepository;
import com.sqidram.example.grading.domain.valueobject.CourseId;
import com.sqidram.example.grading.domain.valueobject.Grade;
import com.sqidram.example.grading.domain.valueobject.Term;
import com.sqidram.example.grading.internal.application.port.StudentRoster;
import com.sqidram.example.student.domain.aggregate.StudentId;
import java.time.Clock;
import org.springframework.stereotype.Service;

/**
 * Use case: record a grade. The student must be in the {@link StudentRoster} and the course in the
 * {@link CourseCatalog}; the grade sheet of the term is opened with the first grade.
 */
@Service
class RecordGradeHandler implements CommandHandler<RecordGradeCommand, Void> {

    private final GradeSheetRepository sheets;
    private final StudentRoster students;
    private final CourseCatalog courses;
    private final DomainEventPublisher events;
    private final Clock clock;

    RecordGradeHandler(
            GradeSheetRepository sheets,
            StudentRoster students,
            CourseCatalog courses,
            DomainEventPublisher events,
            Clock clock) {
        this.sheets = sheets;
        this.students = students;
        this.courses = courses;
        this.events = events;
        this.clock = clock;
    }

    @Override
    public Void handle(RecordGradeCommand command) throws DomainException {
        StudentId student = new StudentId(command.studentId());
        Term term = Term.of(command.term());
        Grade grade = Grade.of(command.grade());
        if (students.nameOf(student).isEmpty()) {
            throw NotFoundException.of("Student", student);
        }
        if (courses.find(command.courseId()).isEmpty()) {
            throw NotFoundException.of("Course", command.courseId());
        }
        GradeSheet sheet =
                sheets.find(student, term).orElseGet(() -> GradeSheet.open(student, term));
        sheet.record(new CourseId(command.courseId()), grade, clock);
        sheets.save(sheet);
        events.publishEventsOf(sheet);
        return null;
    }
}
