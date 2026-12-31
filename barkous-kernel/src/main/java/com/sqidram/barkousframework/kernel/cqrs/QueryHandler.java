// Copyright (c) 2025-2026 sqidram. Licensed under the Apache License, Version 2.0 (see LICENSE).
package com.sqidram.barkousframework.kernel.cqrs;

import com.sqidram.barkousframework.kernel.error.DomainException;

/**
 * Answers one kind of {@link Query}. Declare it as a Spring bean: the {@link QueryBus} finds it
 * from its generic type.
 *
 * @param <Q> the query handled
 * @param <R> the answer
 */
@FunctionalInterface
public interface QueryHandler<Q extends Query<R>, R> {

    /**
     * @throws DomainException when the query cannot be answered, for example an unknown identifier
     */
    R handle(Q query) throws DomainException;
}
