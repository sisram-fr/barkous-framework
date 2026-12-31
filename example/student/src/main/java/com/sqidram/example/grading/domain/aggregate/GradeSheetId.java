// Copyright (c) 2025-2026 sqidram. Licensed under the Apache License, Version 2.0 (see LICENSE).
package com.sqidram.example.grading.domain.aggregate;

import com.sqidram.barkousframework.kernel.ddd.TypedId;
import java.util.UUID;

/** The identifier of a grade sheet. */
public record GradeSheetId(UUID value) implements TypedId<UUID> {

    public static GradeSheetId generate() {
        return new GradeSheetId(UUID.randomUUID());
    }

    @Override
    public String toString() {
        return value.toString();
    }
}
