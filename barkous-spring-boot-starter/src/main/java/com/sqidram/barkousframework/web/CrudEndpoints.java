// Copyright (c) 2025-2026 sqidram. Licensed under the Apache License, Version 2.0 (see LICENSE).
package com.sqidram.barkousframework.web;

/** Relative paths of the endpoints exposed by a {@link CrudRestController}. */
public final class CrudEndpoints {

    public static final String BULK = "bulk";
    public static final String SEARCH = "search";
    public static final String QUERYABLE_ATTRIBUTES = "queryable-attributes";
    public static final String AUTOCOMPLETE = "autocomplete/{attributeName}";
    public static final String BY_ID = "{id}";

    private CrudEndpoints() {}
}
