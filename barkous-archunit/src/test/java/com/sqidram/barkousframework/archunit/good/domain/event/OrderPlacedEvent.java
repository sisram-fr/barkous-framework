package com.sqidram.barkousframework.archunit.good.domain.event;

import org.jmolecules.event.types.DomainEvent;

public record OrderPlacedEvent(String reference) implements DomainEvent {}
