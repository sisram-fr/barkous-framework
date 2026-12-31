// Copyright (c) 2025-2026 sqidram. Licensed under the Apache License, Version 2.0 (see LICENSE).
package com.sqidram.barkousframework.kernel.ddd;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import org.jmolecules.ddd.types.Identifier;
import org.jmolecules.event.types.DomainEvent;
import org.junit.jupiter.api.Test;

class BaseAggregateRootTest {

    record OrderId(UUID value) implements Identifier {}

    record OrderPlaced(OrderId id) implements DomainEvent {}

    record OrderShipped(OrderId id) implements DomainEvent {}

    static class Order extends BaseAggregateRoot<Order, OrderId> {

        private final OrderId id = new OrderId(UUID.randomUUID());

        void place() {
            registerEvent(new OrderPlaced(id));
        }

        void ship() {
            registerEvent(new OrderShipped(id));
        }

        @Override
        public OrderId getId() {
            return id;
        }
    }

    @Test
    void eventsArePulledInOrderAndOnlyOnce() {
        Order order = new Order();
        order.place();
        order.ship();

        assertThat(order.pullDomainEvents())
                .containsExactly(new OrderPlaced(order.getId()), new OrderShipped(order.getId()));
        assertThat(order.pullDomainEvents()).isEmpty();
    }

    @Test
    void publisherSendsTheEventsOfAnAggregate() {
        List<DomainEvent> published = new ArrayList<>();
        DomainEventPublisher publisher = published::add;
        Order order = new Order();
        order.place();

        publisher.publishEventsOf(order);

        assertThat(published).containsExactly(new OrderPlaced(order.getId()));
        assertThat(order.pullDomainEvents()).isEmpty();
    }
}
