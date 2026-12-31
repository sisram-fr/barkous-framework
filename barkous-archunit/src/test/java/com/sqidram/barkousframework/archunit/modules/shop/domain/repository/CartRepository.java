// Copyright (c) 2025-2026 sqidram. Licensed under the Apache License, Version 2.0 (see LICENSE).
package com.sqidram.barkousframework.archunit.modules.shop.domain.repository;

import com.sqidram.barkousframework.archunit.modules.shop.domain.aggregate.CartId;

/** Hidden: only the shop module uses its repositories. */
public interface CartRepository {
    void save(CartId id);
}
