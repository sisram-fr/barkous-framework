// Copyright (c) 2025-2026 sqidram. Licensed under the Apache License, Version 2.0 (see LICENSE).
package com.sqidram.barkousframework.kernel.paging;

import java.util.Locale;
import java.util.Objects;
import org.jmolecules.ddd.annotation.ValueObject;

/**
 * Sort on one property.
 *
 * @param property name of the sorted property
 * @param direction ascending or descending
 */
@ValueObject
public record SortOrder(String property, Direction direction) {

    public enum Direction {
        ASC,
        DESC;

        /**
         * @param value {@code asc} or {@code desc}, case-insensitive
         * @throws IllegalArgumentException for any other value
         */
        public static Direction from(String value) {
            return valueOf(value.trim().toUpperCase(Locale.ROOT));
        }
    }

    public SortOrder {
        Objects.requireNonNull(property, "property");
        Objects.requireNonNull(direction, "direction");
    }

    public static SortOrder asc(String property) {
        return new SortOrder(property, Direction.ASC);
    }

    public static SortOrder desc(String property) {
        return new SortOrder(property, Direction.DESC);
    }
}
