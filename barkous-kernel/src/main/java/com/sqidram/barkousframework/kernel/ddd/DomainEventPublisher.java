// Copyright (c) 2025-2026 sqidram. Licensed under the Apache License, Version 2.0 (see LICENSE).
package com.sqidram.barkousframework.kernel.ddd;

import java.util.Collection;
import org.jmolecules.architecture.hexagonal.SecondaryPort;
import org.jmolecules.event.types.DomainEvent;

/**
 * Publishes domain events to the rest of the application.
 *
 * <p>The Spring Boot starter provides an implementation based on Spring application events, so
 * listeners are plain {@code @EventListener} or {@code @TransactionalEventListener} methods.
 */
@SecondaryPort
public interface DomainEventPublisher {

    void publish(DomainEvent event);

    default void publishAll(Collection<? extends DomainEvent> events) {
        events.forEach(this::publish);
    }

    /** Publishes the events recorded by an aggregate, then forgets them. */
    default void publishEventsOf(BaseAggregateRoot<?, ?> aggregate) {
        publishAll(aggregate.pullDomainEvents());
    }
}
