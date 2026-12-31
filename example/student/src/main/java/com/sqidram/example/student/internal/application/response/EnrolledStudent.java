// Copyright (c) 2025-2026 sqidram. Licensed under the Apache License, Version 2.0 (see LICENSE).
package com.sqidram.example.student.internal.application.response;

import java.util.UUID;

/** Answer of an enrollment: the identifier of the new student. */
public record EnrolledStudent(UUID id) {}
