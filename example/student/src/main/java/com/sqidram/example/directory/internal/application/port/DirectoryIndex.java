// Copyright (c) 2025-2026 sqidram. Licensed under the Apache License, Version 2.0 (see LICENSE).
package com.sqidram.example.directory.internal.application.port;

import com.sqidram.example.directory.internal.application.response.StudentCardView;
import com.sqidram.example.student.domain.aggregate.StudentId;
import org.jmolecules.architecture.hexagonal.SecondaryPort;

/** Where the directory writes its student cards. */
@SecondaryPort
public interface DirectoryIndex {

    /** Adds the card, or replaces it when the student is already in the directory. */
    void put(StudentCardView card);

    /**
     * Gives a new name to a student of the directory.
     *
     * @throws IllegalStateException when the student is not in the directory yet: the event is then
     *     kept by the event publication registry and can be sent again
     */
    void rename(StudentId id, String name);
}
