// Copyright (c) 2025-2026 sqidram. Licensed under the Apache License, Version 2.0 (see LICENSE).
package com.sqidram.example.grading.internal.application.listener;

import com.sqidram.example.grading.internal.application.port.StudentRoster;
import com.sqidram.example.student.domain.event.StudentEnrolledEvent;
import com.sqidram.example.student.domain.event.StudentRenamedEvent;
import org.jmolecules.event.annotation.DomainEventHandler;
import org.springframework.modulith.events.ApplicationModuleListener;
import org.springframework.stereotype.Component;

/**
 * Keeps the {@link StudentRoster} of grading up to date with the events of the student module.
 *
 * <p>{@code @ApplicationModuleListener} runs after the commit of the student, in a transaction of
 * its own. The event publication registry stores each event until this listener has handled it: if
 * the application stops or the listener fails, the event is not lost and can be sent again.
 */
@Component
class StudentRosterListener {

    private final StudentRoster roster;

    StudentRosterListener(StudentRoster roster) {
        this.roster = roster;
    }

    @DomainEventHandler
    @ApplicationModuleListener
    void on(StudentEnrolledEvent event) {
        roster.put(event.studentId(), event.name());
    }

    @DomainEventHandler
    @ApplicationModuleListener
    void on(StudentRenamedEvent event) {
        roster.put(event.studentId(), event.name());
    }
}
