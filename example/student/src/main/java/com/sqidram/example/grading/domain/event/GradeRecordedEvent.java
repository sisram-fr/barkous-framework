// Copyright (c) 2025-2026 sqidram. Licensed under the Apache License, Version 2.0 (see LICENSE).
package com.sqidram.example.grading.domain.event;

import com.sqidram.example.grading.domain.valueobject.CourseId;
import com.sqidram.example.student.domain.aggregate.StudentId;
import java.math.BigDecimal;
import java.time.Instant;
import org.jmolecules.event.types.DomainEvent;

/** A teacher has recorded a grade. Published once the grade sheet is saved. */
public record GradeRecordedEvent(
        StudentId student, String term, CourseId course, BigDecimal grade, Instant occurredOn)
        implements DomainEvent {}
