// Copyright (c) 2025-2026 sqidram. Licensed under the Apache License, Version 2.0 (see LICENSE).
package com.sqidram.example.student.internal.application.query;

import com.sqidram.barkousframework.kernel.cqrs.Query;
import com.sqidram.example.student.domain.aggregate.StudentId;
import com.sqidram.example.student.internal.application.response.StudentView;

/** One student. */
public record GetStudentQuery(StudentId studentId) implements Query<StudentView> {}
