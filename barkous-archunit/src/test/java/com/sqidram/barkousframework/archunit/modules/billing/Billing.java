// Copyright (c) 2025-2026 sqidram. Licensed under the Apache License, Version 2.0 (see LICENSE).
package com.sqidram.barkousframework.archunit.modules.billing;

import com.sqidram.barkousframework.archunit.modules.platform.time.Clocks;
import com.sqidram.barkousframework.archunit.modules.shop.Shop;
import com.sqidram.barkousframework.archunit.modules.shop.domain.aggregate.CartId;

/** Uses the public part of shop only: allowed. */
public class Billing {
    public String bill(Shop shop) {
        CartId cart = shop.open();
        return cart.value() + new Clocks().now();
    }
}
