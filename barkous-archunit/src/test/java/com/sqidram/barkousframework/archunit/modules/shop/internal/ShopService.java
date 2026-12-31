// Copyright (c) 2025-2026 sqidram. Licensed under the Apache License, Version 2.0 (see LICENSE).
package com.sqidram.barkousframework.archunit.modules.shop.internal;

import com.sqidram.barkousframework.archunit.modules.platform.time.Clocks;
import com.sqidram.barkousframework.archunit.modules.shop.Shop;
import com.sqidram.barkousframework.archunit.modules.shop.domain.aggregate.CartId;

/** Hidden: the internal part of the module. */
class ShopService implements Shop {
    private final Clocks clocks = new Clocks();

    @Override
    public CartId open() {
        return new CartId(clocks.now());
    }
}
