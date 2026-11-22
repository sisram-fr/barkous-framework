package com.sqidram.barkousframework.archunit.good.application.command;

import com.sqidram.barkousframework.kernel.cqrs.CommandHandler;

public class PlaceOrderHandler implements CommandHandler<PlaceOrderCommand, Void> {

    @Override
    public Void handle(PlaceOrderCommand command) {
        return null;
    }
}
