// Copyright (c) 2025-2026 sqidram. Licensed under the Apache License, Version 2.0 (see LICENSE).
package com.sqidram.barkousframework.kernel.cqrs;

import com.sqidram.barkousframework.kernel.error.DomainException;

/**
 * Executes one kind of {@link Command}. Declare it as a Spring bean: the {@link CommandBus} finds
 * it from its generic type.
 *
 * @param <C> the command handled
 * @param <R> the result of the command
 */
@FunctionalInterface
public interface CommandHandler<C extends Command<R>, R> {

    /**
     * @throws DomainException when a business rule refuses the command; the transaction is then
     *     rolled back
     */
    R handle(C command) throws DomainException;
}
