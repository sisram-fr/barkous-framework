// Copyright (c) 2025-2026 sqidram. Licensed under the Apache License, Version 2.0 (see LICENSE).
package com.sqidram.example.grading.domain.valueobject;

import java.math.BigDecimal;

/** The mention of a report card, from its weighted average out of 20. */
public enum Mention {
    /** Below 10. */
    FAILED(0),
    /** From 10. */
    PASSED(10),
    /** From 12. */
    FAIRLY_GOOD(12),
    /** From 14. */
    GOOD(14),
    /** From 16. */
    VERY_GOOD(16);

    private final BigDecimal from;

    Mention(int from) {
        this.from = BigDecimal.valueOf(from);
    }

    /** The highest mention reached by this average. */
    public static Mention of(BigDecimal average) {
        Mention mention = FAILED;
        for (Mention candidate : values()) {
            if (average.compareTo(candidate.from) >= 0) {
                mention = candidate;
            }
        }
        return mention;
    }
}
