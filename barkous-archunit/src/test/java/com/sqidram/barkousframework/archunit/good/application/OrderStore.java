// Copyright (c) 2025-2026 sqidram. Licensed under the Apache License, Version 2.0 (see LICENSE).
package com.sqidram.barkousframework.archunit.good.application;

import com.sqidram.barkousframework.archunit.good.application.command.PlaceOrderCommand;
import org.jmolecules.architecture.hexagonal.SecondaryPort;

@SecondaryPort
public interface OrderStore {
    void save(PlaceOrderCommand order);
}
