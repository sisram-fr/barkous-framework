// Copyright (c) 2025-2026 sqidram. Licensed under the Apache License, Version 2.0 (see LICENSE).
package com.sqidram.barkousframework.archunit.good.application.command;

import com.sqidram.barkousframework.kernel.cqrs.CommandHandler;

public class PlaceOrderHandler implements CommandHandler<PlaceOrderCommand, Void> {

    @Override
    public Void handle(PlaceOrderCommand command) {
        return null;
    }
}
