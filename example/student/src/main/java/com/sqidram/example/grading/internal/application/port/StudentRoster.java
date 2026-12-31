// Copyright (c) 2025-2026 sqidram. Licensed under the Apache License, Version 2.0 (see LICENSE).
package com.sqidram.example.grading.internal.application.port;

import com.sqidram.example.student.domain.aggregate.StudentId;
import java.util.Optional;
import org.jmolecules.architecture.hexagonal.SecondaryPort;

/**
 * The students that grading knows: a copy kept up to date by the events of the student module.
 * Grading reads it instead of calling the student module, so it keeps working on its own.
 */
@SecondaryPort
public interface StudentRoster {

    /** Adds the student, or gives it its new name when it is already known. */
    void put(StudentId id, String name);

    /** The name of the student, or empty when grading has never heard of it. */
    Optional<String> nameOf(StudentId id);
}
