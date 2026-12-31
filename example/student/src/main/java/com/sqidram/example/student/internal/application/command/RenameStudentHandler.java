// Copyright (c) 2025-2026 sqidram. Licensed under the Apache License, Version 2.0 (see LICENSE).
package com.sqidram.example.student.internal.application.command;

import com.sqidram.barkousframework.kernel.cqrs.CommandHandler;
import com.sqidram.barkousframework.kernel.ddd.DomainEventPublisher;
import com.sqidram.barkousframework.kernel.error.DomainException;
import com.sqidram.barkousframework.kernel.error.NotFoundException;
import com.sqidram.example.student.domain.aggregate.Student;
import com.sqidram.example.student.domain.repository.StudentRepository;
import java.time.Clock;
import org.springframework.stereotype.Service;

/** Use case: rename a student. The other modules learn it from the event. */
@Service
class RenameStudentHandler implements CommandHandler<RenameStudentCommand, Void> {

    private final StudentRepository students;
    private final DomainEventPublisher events;
    private final Clock clock;

    RenameStudentHandler(StudentRepository students, DomainEventPublisher events, Clock clock) {
        this.students = students;
        this.events = events;
        this.clock = clock;
    }

    @Override
    public Void handle(RenameStudentCommand command) throws DomainException {
        Student student =
                students.findById(command.studentId())
                        .orElseThrow(() -> NotFoundException.of("Student", command.studentId()));
        student.rename(command.name(), clock);
        students.save(student);
        events.publishEventsOf(student);
        return null;
    }
}
