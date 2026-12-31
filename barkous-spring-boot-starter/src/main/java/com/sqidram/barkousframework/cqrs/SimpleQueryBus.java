// Copyright (c) 2025-2026 sqidram. Licensed under the Apache License, Version 2.0 (see LICENSE).
package com.sqidram.barkousframework.cqrs;

import com.sqidram.barkousframework.kernel.cqrs.Query;
import com.sqidram.barkousframework.kernel.cqrs.QueryBus;
import com.sqidram.barkousframework.kernel.cqrs.QueryHandler;
import com.sqidram.barkousframework.kernel.error.DomainException;
import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.Nullable;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.SmartInitializingSingleton;

/**
 * {@link QueryBus} running each query handler of the application in a read-only transaction.
 * Handlers are collected when the application starts, so a duplicate handler fails the startup.
 */
@Slf4j
public class SimpleQueryBus implements QueryBus, SmartInitializingSingleton {

    private final ObjectProvider<QueryHandler<?, ?>> handlerBeans;
    private final TransactionRunner transactionRunner;
    private volatile @Nullable HandlerRegistry<QueryHandler<?, ?>> registry;

    public SimpleQueryBus(
            ObjectProvider<QueryHandler<?, ?>> handlerBeans, TransactionRunner transactionRunner) {
        this.handlerBeans = handlerBeans;
        this.transactionRunner = transactionRunner;
    }

    @Override
    public void afterSingletonsInstantiated() {
        log.debug("{} query handlers", registry().size());
    }

    @Override
    @SuppressWarnings("unchecked")
    public <R> R ask(Query<R> query) throws DomainException {
        QueryHandler<Query<R>, R> handler =
                (QueryHandler<Query<R>, R>) registry().handlerOf(query.getClass());
        return transactionRunner.run(true, () -> handler.handle(query));
    }

    private HandlerRegistry<QueryHandler<?, ?>> registry() {
        HandlerRegistry<QueryHandler<?, ?>> current = registry;
        if (current == null) {
            synchronized (this) {
                current = registry;
                if (current == null) {
                    current =
                            new HandlerRegistry<>(
                                    QueryHandler.class, handlerBeans.orderedStream().toList());
                    registry = current;
                }
            }
        }
        return current;
    }
}
