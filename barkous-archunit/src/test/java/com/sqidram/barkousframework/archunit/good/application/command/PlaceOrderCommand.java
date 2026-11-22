package com.sqidram.barkousframework.archunit.good.application.command;

import com.sqidram.barkousframework.kernel.cqrs.Command;

public record PlaceOrderCommand(String reference) implements Command<Void> {}
