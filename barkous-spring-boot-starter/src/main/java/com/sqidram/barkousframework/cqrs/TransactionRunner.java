// Copyright (c) 2025-2026 sqidram. Licensed under the Apache License, Version 2.0 (see LICENSE).
package com.sqidram.barkousframework.cqrs;

import com.sqidram.barkousframework.kernel.error.DomainException;

/** Runs the work of a handler, inside a transaction when the application has one. */
public interface TransactionRunner {

    /** Runs the work as it is, without transaction. Used when there is no transaction manager. */
    TransactionRunner NONE =
            new TransactionRunner() {
                @Override
                public <T> T run(boolean readOnly, Work<T> work) throws DomainException {
                    return work.run();
                }
            };

    /**
     * @param readOnly {@code true} for queries
     * @throws DomainException thrown by the work, after the transaction is rolled back
     */
    <T> T run(boolean readOnly, Work<T> work) throws DomainException;

    /** The work of a handler. */
    @FunctionalInterface
    interface Work<T> {
        T run() throws DomainException;
    }
}
