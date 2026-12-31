// Copyright (c) 2025-2026 sqidram. Licensed under the Apache License, Version 2.0 (see LICENSE).
package com.sqidram.example.student.internal.application.command;

import com.sqidram.barkousframework.kernel.cqrs.CommandHandler;
import com.sqidram.barkousframework.kernel.ddd.DomainEventPublisher;
import com.sqidram.barkousframework.kernel.error.DomainException;
import com.sqidram.barkousframework.kernel.security.CurrentUser;
import com.sqidram.example.student.domain.aggregate.Student;
import com.sqidram.example.student.domain.aggregate.StudentId;
import com.sqidram.example.student.domain.repository.StudentRepository;
import com.sqidram.example.student.domain.service.StudentEnrollmentService;
import com.sqidram.example.student.domain.valueobject.Email;
import org.springframework.stereotype.Service;

/**
 * Use case: enroll a student. It only coordinates: the rules are in the {@link
 * StudentEnrollmentService} domain service; the handler gives it the current user, saves the
 * student and publishes the events.
 */
@Service
class EnrollStudentHandler implements CommandHandler<EnrollStudentCommand, StudentId> {

    private final StudentEnrollmentService enrollment;
    private final StudentRepository students;
    private final DomainEventPublisher events;
    private final CurrentUser currentUser;

    EnrollStudentHandler(
            StudentEnrollmentService enrollment,
            StudentRepository students,
            DomainEventPublisher events,
            CurrentUser currentUser) {
        this.enrollment = enrollment;
        this.students = students;
        this.events = events;
        this.currentUser = currentUser;
    }

    @Override
    public StudentId handle(EnrollStudentCommand command) throws DomainException {
        Student student =
                enrollment.enroll(
                        command.name(),
                        Email.of(command.email()),
                        currentUser.usernameOr("system"));
        students.save(student);
        events.publishEventsOf(student);
        return student.getId();
    }
}
