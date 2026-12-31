// Copyright (c) 2025-2026 sqidram. Licensed under the Apache License, Version 2.0 (see LICENSE).
package com.sqidram.barkousframework.cqrs;

import com.sqidram.barkousframework.kernel.cqrs.Command;
import com.sqidram.barkousframework.kernel.cqrs.CommandBus;
import com.sqidram.barkousframework.kernel.cqrs.CommandHandler;
import com.sqidram.barkousframework.kernel.error.DomainException;
import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.Nullable;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.SmartInitializingSingleton;

/**
 * {@link CommandBus} running each command handler of the application in a transaction. Handlers are
 * collected when the application starts, so a duplicate handler fails the startup.
 */
@Slf4j
public class SimpleCommandBus implements CommandBus, SmartInitializingSingleton {

    private final ObjectProvider<CommandHandler<?, ?>> handlerBeans;
    private final TransactionRunner transactionRunner;
    private volatile @Nullable HandlerRegistry<CommandHandler<?, ?>> registry;

    public SimpleCommandBus(
            ObjectProvider<CommandHandler<?, ?>> handlerBeans,
            TransactionRunner transactionRunner) {
        this.handlerBeans = handlerBeans;
        this.transactionRunner = transactionRunner;
    }

    @Override
    public void afterSingletonsInstantiated() {
        log.debug("{} command handlers", registry().size());
    }

    @Override
    @SuppressWarnings("unchecked")
    public <R> R dispatch(Command<R> command) throws DomainException {
        CommandHandler<Command<R>, R> handler =
                (CommandHandler<Command<R>, R>) registry().handlerOf(command.getClass());
        log.debug("Dispatch {}", command.getClass().getSimpleName());
        return transactionRunner.run(false, () -> handler.handle(command));
    }

    private HandlerRegistry<CommandHandler<?, ?>> registry() {
        HandlerRegistry<CommandHandler<?, ?>> current = registry;
        if (current == null) {
            synchronized (this) {
                current = registry;
                if (current == null) {
                    current =
                            new HandlerRegistry<>(
                                    CommandHandler.class, handlerBeans.orderedStream().toList());
                    registry = current;
                }
            }
        }
        return current;
    }
}
