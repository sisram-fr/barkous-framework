// Copyright (c) 2025-2026 sqidram. Licensed under the Apache License, Version 2.0 (see LICENSE).
package com.sqidram.barkousframework.archunit.bad.domain;

import com.sqidram.barkousframework.archunit.bad.infrastructure.MisplacedHandler;

/** Points outwards: the domain must not know the infrastructure. */
public class LeakyOrder {

    private final MisplacedHandler handler = new MisplacedHandler();

    MisplacedHandler handler() {
        return handler;
    }
}
