// Copyright (c) 2025-2026 sqidram. Licensed under the Apache License, Version 2.0 (see LICENSE).
package com.sqidram.example.student.domain.event;

import com.sqidram.example.student.domain.aggregate.StudentId;
import java.time.Instant;
import org.jmolecules.event.types.DomainEvent;

/**
 * A student has just been enrolled by {@code enrolledBy}, the user name of the person who did it.
 * Published once the student is saved.
 */
public record StudentEnrolledEvent(
        StudentId studentId, String name, String email, String enrolledBy, Instant occurredOn)
        implements DomainEvent {}
