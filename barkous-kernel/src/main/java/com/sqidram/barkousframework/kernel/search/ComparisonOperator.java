// Copyright (c) 2025-2026 sqidram. Licensed under the Apache License, Version 2.0 (see LICENSE).
package com.sqidram.barkousframework.kernel.search;

import java.util.Arrays;

/** How a searched value is compared with an attribute. The label is the token of the query. */
public enum ComparisonOperator {
    GREATER_OR_EQUAL("gte"),
    GREATER_THAN("gt"),
    LESS_OR_EQUAL("lte"),
    LESS_THAN("lt"),
    EQUALS("eq"),
    LIKE("like"),
    CONTAINS("contains"),
    STARTS_WITH("startWith"),
    ENDS_WITH("endWith");

    private final String label;

    ComparisonOperator(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    /**
     * @param label token of the query, case-insensitive
     * @throws InvalidSearchQueryException when no operator has this label
     */
    public static ComparisonOperator fromLabel(String label) {
        return Arrays.stream(values())
                .filter(operator -> operator.label.equalsIgnoreCase(label))
                .findFirst()
                .orElseThrow(() ->
                        new InvalidSearchQueryException("Unrecognized operator", null, label));
    }
}
