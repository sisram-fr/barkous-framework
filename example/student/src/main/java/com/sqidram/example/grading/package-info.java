// Copyright (c) 2025-2026 sqidram. Licensed under the Apache License, Version 2.0 (see LICENSE).
/**
 * Grading: the second core domain of the example. Teachers record grades; the report card of a term
 * is computed from them, weighted by the credits of each course.
 *
 * <p>It talks to the other modules in three ways, always through their public part:
 *
 * <ul>
 *   <li>it listens to the events of the student module, and keeps its own list of students;
 *   <li>it calls {@code CourseCatalog} to read the credits of the courses;
 *   <li>it implements {@code CourseDeletionCheck}, so a graded course is not deleted.
 * </ul>
 */
@BoundedContext(name = "Grading")
@NullMarked
package com.sqidram.example.grading;

import org.jmolecules.ddd.annotation.BoundedContext;
import org.jspecify.annotations.NullMarked;
