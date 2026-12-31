// Copyright (c) 2025-2026 sqidram. Licensed under the Apache License, Version 2.0 (see LICENSE).
package com.sqidram.example.course;

import java.util.Optional;
import org.jmolecules.architecture.onion.simplified.ApplicationRing;

/**
 * Asked before a course is deleted. The course module declares this interface; the modules that use
 * courses implement it. This way, course does not depend on them: the dependency is reversed, and
 * there is no cycle.
 */
@ApplicationRing
public interface CourseDeletionCheck {

    /**
     * Why the course must be kept, or empty when this module does not need it.
     *
     * @param courseId the course to delete
     */
    Optional<String> reasonToKeep(long courseId);
}
