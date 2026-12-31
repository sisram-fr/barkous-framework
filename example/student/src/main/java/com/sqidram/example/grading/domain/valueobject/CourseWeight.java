// Copyright (c) 2025-2026 sqidram. Licensed under the Apache License, Version 2.0 (see LICENSE).
package com.sqidram.example.grading.domain.valueobject;

import org.jmolecules.ddd.annotation.ValueObject;

/** How much a course counts in the report card: its number of credits. */
@ValueObject
public record CourseWeight(CourseId course, int credits) {}
