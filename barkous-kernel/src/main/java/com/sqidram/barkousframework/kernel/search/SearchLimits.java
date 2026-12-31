// Copyright (c) 2025-2026 sqidram. Licensed under the Apache License, Version 2.0 (see LICENSE).
package com.sqidram.barkousframework.kernel.search;

import org.jmolecules.ddd.annotation.ValueObject;

/**
 * Guard rails applied to client search queries.
 *
 * @param maxCriteria maximum number of criteria in one search query
 * @param maxValueLength maximum length of a searched value
 * @param maxPageSize maximum page size; larger requested pages are reduced to it
 */
@ValueObject
public record SearchLimits(int maxCriteria, int maxValueLength, int maxPageSize) {

    public SearchLimits {
        if (maxCriteria < 1 || maxValueLength < 1 || maxPageSize < 1) {
            throw new IllegalArgumentException("Every search limit must be at least 1");
        }
    }

    /** 10 criteria, values of 100 characters, pages of 100 elements. */
    public static SearchLimits defaults() {
        return new SearchLimits(10, 100, 100);
    }
}
