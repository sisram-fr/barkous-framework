// Copyright (c) 2025-2026 sqidram. Licensed under the Apache License, Version 2.0 (see LICENSE).
package com.sqidram.example.grading.domain.valueobject;

import com.sqidram.barkousframework.kernel.ddd.TypedId;

/** The identifier of a course of the catalog. Grading only keeps the identifier, not the course. */
public record CourseId(Long value) implements TypedId<Long> {

    @Override
    public String toString() {
        return value.toString();
    }
}
