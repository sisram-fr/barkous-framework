// Copyright (c) 2025-2026 sqidram. Licensed under the Apache License, Version 2.0 (see LICENSE).
package com.sqidram.barkousframework.kernel.cqrs;

import com.sqidram.barkousframework.kernel.error.DomainException;
import org.jmolecules.architecture.hexagonal.PrimaryPort;

/**
 * Sends a {@link Command} to its handler. Adapters (REST controllers, batches, listeners) use it
 * instead of calling the handlers directly.
 */
@PrimaryPort
public interface CommandBus {

    /**
     * Runs the handler of the command in a transaction.
     *
     * @throws DomainException when the handler refuses the command
     * @throws MissingHandlerException when no handler is declared for this command
     */
    <R> R dispatch(Command<R> command) throws DomainException;
}
