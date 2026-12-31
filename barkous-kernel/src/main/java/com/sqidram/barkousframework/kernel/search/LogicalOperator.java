// Copyright (c) 2025-2026 sqidram. Licensed under the Apache License, Version 2.0 (see LICENSE).
package com.sqidram.barkousframework.kernel.search;

import java.util.Arrays;

/** How a criterion is combined with the previous ones. The label is the token of the query. */
public enum LogicalOperator {
    AND("and"),
    AND_NOT("andNot"),
    OR("or"),
    OR_NOT("orNot");

    private final String label;

    LogicalOperator(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    /**
     * @param label token of the query, case-insensitive
     * @throws InvalidSearchQueryException when no operator has this label
     */
    public static LogicalOperator fromLabel(String label) {
        return Arrays.stream(values())
                .filter(operator -> operator.label.equalsIgnoreCase(label))
                .findFirst()
                .orElseThrow(() ->
                        new InvalidSearchQueryException(
                                "Unrecognized logical operator", null, label));
    }
}
