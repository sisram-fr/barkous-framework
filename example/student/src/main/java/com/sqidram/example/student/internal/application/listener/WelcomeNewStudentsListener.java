// Copyright (c) 2025-2026 sqidram. Licensed under the Apache License, Version 2.0 (see LICENSE).
package com.sqidram.example.student.internal.application.listener;

import com.sqidram.example.student.domain.event.StudentEnrolledEvent;
import lombok.extern.slf4j.Slf4j;
import org.jmolecules.event.annotation.DomainEventHandler;
import org.springframework.modulith.events.ApplicationModuleListener;
import org.springframework.stereotype.Component;

/**
 * Reacts to {@link StudentEnrolledEvent} once the enrollment is committed. A real application would
 * send a welcome email here.
 */
@Slf4j
@Component
class WelcomeNewStudentsListener {

    @DomainEventHandler
    @ApplicationModuleListener
    void on(StudentEnrolledEvent event) {
        log.info(
                "Welcome {} ({}), enrolled by {}", event.name(), event.email(), event.enrolledBy());
    }
}
