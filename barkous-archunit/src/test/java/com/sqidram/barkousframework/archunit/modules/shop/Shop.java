// Copyright (c) 2025-2026 sqidram. Licensed under the Apache License, Version 2.0 (see LICENSE).
package com.sqidram.barkousframework.archunit.modules.shop;

import com.sqidram.barkousframework.archunit.modules.shop.domain.aggregate.CartId;

/** The public API of the shop module. */
public interface Shop {
    CartId open();
}
