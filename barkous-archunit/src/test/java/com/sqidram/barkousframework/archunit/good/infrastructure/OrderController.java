// Copyright (c) 2025-2026 sqidram. Licensed under the Apache License, Version 2.0 (see LICENSE).
package com.sqidram.barkousframework.archunit.good.infrastructure;

import com.sqidram.barkousframework.archunit.good.application.command.PlaceOrderCommand;
import com.sqidram.barkousframework.archunit.good.application.command.PlaceOrderHandler;
import org.jmolecules.architecture.hexagonal.PrimaryAdapter;
import org.springframework.stereotype.Controller;

/** A controller only calls the application, and nothing calls it. */
@PrimaryAdapter
@Controller
public class OrderController {
    private final PlaceOrderHandler handler = new PlaceOrderHandler();

    public void place(PlaceOrderCommand order) {
        handler.handle(order);
    }
}
