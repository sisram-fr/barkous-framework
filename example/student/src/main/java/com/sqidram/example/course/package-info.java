// Copyright (c) 2025-2026 sqidram. Licensed under the Apache License, Version 2.0 (see LICENSE).
/**
 * Courses: a supporting context of the example. A course is simple reference data with no rules, so
 * it uses the ready-made Barkous CRUD ({@code CrudService}, {@code JpaCrudService}, {@code
 * CrudRestController}) instead of commands, queries and a separate domain model.
 *
 * <p>Use this style only for such data. Rules and invariants belong in a core domain built like the
 * students.
 */
@BoundedContext(name = "Courses")
@NullMarked
package com.sqidram.example.course;

import org.jmolecules.ddd.annotation.BoundedContext;
import org.jspecify.annotations.NullMarked;
