// Copyright (c) 2025-2026 sqidram. Licensed under the Apache License, Version 2.0 (see LICENSE).
package com.sqidram.barkousframework.archunit.bad.infrastructure;

import com.sqidram.barkousframework.kernel.search.Queryable;

/** A storage model that carries the search contract: renaming a column would change the API. */
public class OrderTable {

    @Queryable String customer;
}
