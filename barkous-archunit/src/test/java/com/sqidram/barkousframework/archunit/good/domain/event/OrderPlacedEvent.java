// Copyright (c) 2025-2026 sqidram. Licensed under the Apache License, Version 2.0 (see LICENSE).
package com.sqidram.barkousframework.archunit.good.domain.event;

import org.jmolecules.event.types.DomainEvent;

public record OrderPlacedEvent(String reference) implements DomainEvent {}
