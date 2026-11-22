package com.sqidram.barkousframework.archunit.good.infrastructure.adapter;

import com.sqidram.barkousframework.archunit.good.application.OrderStore;
import com.sqidram.barkousframework.archunit.good.application.command.PlaceOrderCommand;
import org.jmolecules.architecture.hexagonal.SecondaryAdapter;

@SecondaryAdapter
public class InMemoryOrderStoreAdapter implements OrderStore {
    @Override
    public void save(PlaceOrderCommand order) {}
}
