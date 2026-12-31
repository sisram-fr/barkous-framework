// Copyright (c) 2025-2026 sqidram. Licensed under the Apache License, Version 2.0 (see LICENSE).
package com.sqidram.barkousframework.archunit.bad.domain;

import org.jmolecules.event.types.DomainEvent;

/** A domain event with an unclear name, outside domain.event. */
public record OrderCreated(String reference) implements DomainEvent {}
