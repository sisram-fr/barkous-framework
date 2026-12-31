// Copyright (c) 2025-2026 sqidram. Licensed under the Apache License, Version 2.0 (see LICENSE).
package com.sqidram.barkousframework.kernel.paging;

import org.jmolecules.ddd.annotation.ValueObject;

/**
 * Position of a page in the whole result.
 *
 * @param number zero-based page number
 * @param size requested page size
 * @param totalElements number of elements of the whole result
 * @param totalPages number of pages of the whole result
 */
@ValueObject
public record PageMetadata(int number, int size, long totalElements, int totalPages) {

    public static PageMetadata of(int number, int size, long totalElements) {
        int totalPages = size == 0 ? 1 : (int) Math.ceil((double) totalElements / size);
        return new PageMetadata(number, size, totalElements, totalPages);
    }

    public boolean hasNext() {
        return number + 1 < totalPages;
    }

    public boolean hasPrevious() {
        return number > 0;
    }
}
