// Copyright (c) 2025-2026 sqidram. Licensed under the Apache License, Version 2.0 (see LICENSE).
package com.sqidram.barkousframework.archunit.bad.infrastructure;

import org.jmolecules.architecture.hexagonal.PrimaryAdapter;

/** A primary adapter that skips the application and calls a secondary adapter. */
@PrimaryAdapter
public class OrderController {
    private final JdbcOrders orders = new JdbcOrders();

    public void place() {
        orders.save();
    }
}
