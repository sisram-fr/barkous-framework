// Copyright (c) 2025-2026 sqidram. Licensed under the Apache License, Version 2.0 (see LICENSE).
package com.sqidram.barkousframework.kernel.ddd;

import java.util.ArrayList;
import java.util.List;
import org.jmolecules.ddd.types.AggregateRoot;
import org.jmolecules.ddd.types.Identifier;
import org.jmolecules.event.types.DomainEvent;

/**
 * Base class for an aggregate root that records domain events.
 *
 * <p>The aggregate calls {@link #registerEvent} when something important happens. The code that
 * saves the aggregate then takes the events with {@link #pullDomainEvents} and publishes them,
 * usually with a {@link DomainEventPublisher}.
 *
 * @param <A> the aggregate type itself
 * @param <ID> the typed identifier of the aggregate
 */
public abstract class BaseAggregateRoot<A extends BaseAggregateRoot<A, ID>, ID extends Identifier>
        implements AggregateRoot<A, ID> {

    private final transient List<DomainEvent> domainEvents = new ArrayList<>();

    /** Records an event. It is published later, after the aggregate is saved. */
    protected void registerEvent(DomainEvent event) {
        domainEvents.add(event);
    }

    /**
     * Returns the recorded events and forgets them, so each event is published only once.
     *
     * @return the events in the order they were recorded
     */
    public List<DomainEvent> pullDomainEvents() {
        List<DomainEvent> events = List.copyOf(domainEvents);
        domainEvents.clear();
        return events;
    }
}
