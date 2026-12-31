// Copyright (c) 2025-2026 sqidram. Licensed under the Apache License, Version 2.0 (see LICENSE).
package com.sqidram.barkousframework.cqrs;

import com.sqidram.barkousframework.kernel.cqrs.CommandBus;
import com.sqidram.barkousframework.kernel.cqrs.CommandHandler;
import com.sqidram.barkousframework.kernel.cqrs.QueryBus;
import com.sqidram.barkousframework.kernel.cqrs.QueryHandler;
import com.sqidram.barkousframework.kernel.ddd.DomainEventPublisher;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.transaction.PlatformTransactionManager;

/**
 * Commands, queries and domain events. Always active: the buses only need Spring itself. Handlers
 * run in transactions when Spring transactions are on the classpath (the data feature brings them).
 */
@AutoConfiguration(
        afterName =
                "org.springframework.boot.transaction.autoconfigure.TransactionAutoConfiguration")
public class BarkousCqrsAutoConfiguration {

    @Bean
    @ConditionalOnMissingBean
    public CommandBus commandBus(
            ObjectProvider<CommandHandler<?, ?>> handlers,
            ObjectProvider<TransactionRunner> transactionRunner) {
        return new SimpleCommandBus(
                handlers, transactionRunner.getIfAvailable(() -> TransactionRunner.NONE));
    }

    @Bean
    @ConditionalOnMissingBean
    public QueryBus queryBus(
            ObjectProvider<QueryHandler<?, ?>> handlers,
            ObjectProvider<TransactionRunner> transactionRunner) {
        return new SimpleQueryBus(
                handlers, transactionRunner.getIfAvailable(() -> TransactionRunner.NONE));
    }

    @Bean
    @ConditionalOnMissingBean
    public DomainEventPublisher domainEventPublisher(ApplicationEventPublisher publisher) {
        return new SpringDomainEventPublisher(publisher);
    }

    /** Transactions for the handlers, when Spring transactions are on the classpath. */
    @Configuration(proxyBeanMethods = false)
    @ConditionalOnClass(name = "org.springframework.transaction.support.TransactionTemplate")
    static class TransactionConfiguration {

        @Bean
        @ConditionalOnMissingBean
        TransactionRunner barkousTransactionRunner(
                ObjectProvider<PlatformTransactionManager> transactionManager) {
            return new SpringTransactionRunner(transactionManager);
        }
    }
}
