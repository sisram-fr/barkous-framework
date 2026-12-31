// Copyright (c) 2025-2026 sqidram. Licensed under the Apache License, Version 2.0 (see LICENSE).
package com.sqidram.example.directory.internal.application.listener;

import com.sqidram.example.directory.internal.application.port.DirectoryIndex;
import com.sqidram.example.directory.internal.application.response.StudentCardView;
import com.sqidram.example.student.domain.event.StudentEnrolledEvent;
import com.sqidram.example.student.domain.event.StudentRenamedEvent;
import java.time.LocalDate;
import java.time.ZoneOffset;
import org.jmolecules.event.annotation.DomainEventHandler;
import org.springframework.modulith.events.ApplicationModuleListener;
import org.springframework.stereotype.Component;

/**
 * Copies the students into the {@link DirectoryIndex}, from the events of the student module.
 *
 * <p>Elasticsearch is not in the transaction of the student. The event publication registry (stored
 * with the students, in the database) keeps each event until this listener has handled it: when
 * Elasticsearch is down, the event is not lost and can be sent again.
 */
@Component
class DirectoryListener {

    private final DirectoryIndex index;

    DirectoryListener(DirectoryIndex index) {
        this.index = index;
    }

    @DomainEventHandler
    @ApplicationModuleListener
    void on(StudentEnrolledEvent event) {
        index.put(
                new StudentCardView(
                        event.studentId().value(),
                        event.name(),
                        event.email(),
                        LocalDate.ofInstant(event.occurredOn(), ZoneOffset.UTC)));
    }

    @DomainEventHandler
    @ApplicationModuleListener
    void on(StudentRenamedEvent event) {
        index.rename(event.studentId(), event.name());
    }
}
