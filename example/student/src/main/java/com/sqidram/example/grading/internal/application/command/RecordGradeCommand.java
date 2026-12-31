// Copyright (c) 2025-2026 sqidram. Licensed under the Apache License, Version 2.0 (see LICENSE).
package com.sqidram.example.grading.internal.application.command;

import com.sqidram.barkousframework.kernel.cqrs.Command;
import java.math.BigDecimal;
import java.util.UUID;

/** Record a grade of a student, in a course, for a term such as {@code 2026-T1}. */
public record RecordGradeCommand(UUID studentId, String term, long courseId, BigDecimal grade)
        implements Command<Void> {}
