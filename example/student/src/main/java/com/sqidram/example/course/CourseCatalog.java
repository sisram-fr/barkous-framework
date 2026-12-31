// Copyright (c) 2025-2026 sqidram. Licensed under the Apache License, Version 2.0 (see LICENSE).
package com.sqidram.example.course;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import org.jmolecules.architecture.onion.simplified.ApplicationRing;

/**
 * What the course module offers to the other modules: read the courses of the catalog. It is an
 * application service: the domain of another module must not call it.
 */
@ApplicationRing
public interface CourseCatalog {

    /** The course, or empty when no course has this identifier. */
    Optional<CourseSummary> find(long id);

    /** The courses that still exist among these identifiers. */
    List<CourseSummary> findAll(Collection<Long> ids);

    /** A course as seen from another module. */
    record CourseSummary(long id, String code, String title, int credits) {}
}
