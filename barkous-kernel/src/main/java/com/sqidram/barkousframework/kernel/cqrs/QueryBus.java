package com.sqidram.barkousframework.kernel.cqrs;

import com.sqidram.barkousframework.kernel.error.DomainException;
import org.jmolecules.architecture.hexagonal.PrimaryPort;

/** Sends a {@link Query} to its handler and returns the answer. */
@PrimaryPort
public interface QueryBus {

    /**
     * Runs the handler of the query in a read-only transaction.
     *
     * @throws DomainException when the handler cannot answer
     * @throws MissingHandlerException when no handler is declared for this query
     */
    <R> R ask(Query<R> query) throws DomainException;
}
