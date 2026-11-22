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
