// Copyright (c) 2025-2026 sqidram. Licensed under the Apache License, Version 2.0 (see LICENSE).
package com.sqidram.barkousframework.cqrs;

import com.sqidram.barkousframework.kernel.ddd.DomainEventPublisher;
import org.jmolecules.event.types.DomainEvent;
import org.springframework.context.ApplicationEventPublisher;

/**
 * Publishes domain events as Spring application events.
 *
 * <p>Listen to them with {@code @EventListener}, or with {@code @TransactionalEventListener} to
 * react only once the transaction of the command is committed.
 */
public class SpringDomainEventPublisher implements DomainEventPublisher {

    private final ApplicationEventPublisher applicationEventPublisher;

    public SpringDomainEventPublisher(ApplicationEventPublisher applicationEventPublisher) {
        this.applicationEventPublisher = applicationEventPublisher;
    }

    @Override
    public void publish(DomainEvent event) {
        applicationEventPublisher.publishEvent(event);
    }
}
