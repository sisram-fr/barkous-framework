// Copyright (c) 2025-2026 sqidram. Licensed under the Apache License, Version 2.0 (see LICENSE).
package com.sqidram.barkousframework.archunit.good.domain.repository;

import org.jmolecules.ddd.annotation.Repository;

@Repository
public interface OrderRepository {
    boolean exists(String reference);
}
