// Copyright (c) 2025-2026 sqidram. Licensed under the Apache License, Version 2.0 (see LICENSE).
package com.sqidram.barkousframework.archunit.badmodules.billing;

import com.sqidram.barkousframework.archunit.badmodules.shop.domain.repository.CartRepository;

/** Uses a repository of shop: not allowed. */
public class Billing {
    public void bill(CartRepository carts) {
        carts.save("1");
    }
}
