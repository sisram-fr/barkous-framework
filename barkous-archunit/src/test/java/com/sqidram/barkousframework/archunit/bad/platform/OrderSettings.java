package com.sqidram.barkousframework.archunit.bad.platform;

import com.sqidram.barkousframework.archunit.bad.infrastructure.JdbcOrders;

/** Shared technical code that wrongly knows a business module. */
public class OrderSettings {
    private final JdbcOrders orders = new JdbcOrders();

    public void reset() {
        orders.save();
    }
}
