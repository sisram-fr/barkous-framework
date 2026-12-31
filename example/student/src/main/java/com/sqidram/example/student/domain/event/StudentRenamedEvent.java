// Copyright (c) 2025-2026 sqidram. Licensed under the Apache License, Version 2.0 (see LICENSE).
package com.sqidram.example.student.domain.event;

import com.sqidram.example.student.domain.aggregate.StudentId;
import java.time.Instant;
import org.jmolecules.event.types.DomainEvent;

/** A student has a new name. Published once the student is saved. */
public record StudentRenamedEvent(StudentId studentId, String name, Instant occurredOn)
        implements DomainEvent {}
