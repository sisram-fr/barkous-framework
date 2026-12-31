// Copyright (c) 2025-2026 sqidram. Licensed under the Apache License, Version 2.0 (see LICENSE).
package com.sqidram.barkousframework.archunit.good.infrastructure.adapter;

import com.sqidram.barkousframework.archunit.good.application.OrderStore;
import com.sqidram.barkousframework.archunit.good.application.command.PlaceOrderCommand;
import org.jmolecules.architecture.hexagonal.SecondaryAdapter;

@SecondaryAdapter
public class InMemoryOrderStoreAdapter implements OrderStore {
    @Override
    public void save(PlaceOrderCommand order) {}
}
