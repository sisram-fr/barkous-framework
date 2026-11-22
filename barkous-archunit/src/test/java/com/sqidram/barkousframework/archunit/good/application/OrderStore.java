package com.sqidram.barkousframework.archunit.good.application;

import com.sqidram.barkousframework.archunit.good.application.command.PlaceOrderCommand;
import org.jmolecules.architecture.hexagonal.SecondaryPort;

@SecondaryPort
public interface OrderStore {
    void save(PlaceOrderCommand order);
}
