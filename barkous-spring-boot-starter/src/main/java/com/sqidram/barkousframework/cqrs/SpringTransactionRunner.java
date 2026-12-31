// Copyright (c) 2025-2026 sqidram. Licensed under the Apache License, Version 2.0 (see LICENSE).
package com.sqidram.barkousframework.cqrs;

import com.sqidram.barkousframework.kernel.error.DomainException;
import org.jspecify.annotations.Nullable;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

/**
 * Runs each handler in a Spring transaction. A {@link DomainException} or any runtime exception
 * rolls the transaction back. Without a transaction manager, the work runs as it is.
 */
public class SpringTransactionRunner implements TransactionRunner {

    private final ObjectProvider<PlatformTransactionManager> transactionManager;

    public SpringTransactionRunner(ObjectProvider<PlatformTransactionManager> transactionManager) {
        this.transactionManager = transactionManager;
    }

    @Override
    public <T> T run(boolean readOnly, Work<T> work) throws DomainException {
        PlatformTransactionManager manager = transactionManager.getIfAvailable();
        if (manager == null) {
            return work.run();
        }
        TransactionTemplate template = new TransactionTemplate(manager);
        template.setReadOnly(readOnly);
        Outcome<T> outcome =
                template.execute(status -> {
                    try {
                        return new Outcome<>(work.run(), null);
                    } catch (DomainException exception) {
                        status.setRollbackOnly();
                        return new Outcome<>(null, exception);
                    }
                });
        if (outcome == null) {
            throw new IllegalStateException("The transaction returned no outcome");
        }
        if (outcome.failure() != null) {
            throw outcome.failure();
        }
        return outcome.value();
    }

    /** The result of the work, or the business error that rolled the transaction back. */
    private record Outcome<T>(@Nullable T value, @Nullable DomainException failure) {}
}
