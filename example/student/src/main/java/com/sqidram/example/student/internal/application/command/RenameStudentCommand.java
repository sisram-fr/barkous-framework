// Copyright (c) 2025-2026 sqidram. Licensed under the Apache License, Version 2.0 (see LICENSE).
package com.sqidram.example.student.internal.application.command;

import com.sqidram.barkousframework.kernel.cqrs.Command;
import com.sqidram.example.student.domain.aggregate.StudentId;

/** Change the name of a student. */
public record RenameStudentCommand(StudentId studentId, String name) implements Command<Void> {}
