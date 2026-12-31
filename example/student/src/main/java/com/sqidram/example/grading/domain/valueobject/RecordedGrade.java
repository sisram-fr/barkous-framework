// Copyright (c) 2025-2026 sqidram. Licensed under the Apache License, Version 2.0 (see LICENSE).
package com.sqidram.example.grading.domain.valueobject;

import org.jmolecules.ddd.annotation.ValueObject;

/** A grade obtained in a course. */
@ValueObject
public record RecordedGrade(CourseId course, Grade grade) {}
