// Copyright (c) 2025-2026 sqidram. Licensed under the Apache License, Version 2.0 (see LICENSE).
package com.sqidram.barkousframework.data;

import com.sqidram.barkousframework.kernel.search.SearchLimits;
import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

/** Guard rails applied to client search queries ({@code barkous.search.*}). */
@Data
@ConfigurationProperties(prefix = "barkous.search")
public class BarkousSearchProperties {

    /** Maximum number of criteria in one search query. */
    private int maxCriteria = 10;

    /** Maximum length of a searched value. */
    private int maxValueLength = 100;

    /** Maximum page size; larger requested pages are reduced to it. */
    private int maxPageSize = 100;

    /** The same limits, as the kernel type used by {@code Searcher}. */
    public SearchLimits toLimits() {
        return new SearchLimits(maxCriteria, maxValueLength, maxPageSize);
    }
}
