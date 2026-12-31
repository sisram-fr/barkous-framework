// Copyright (c) 2025-2026 sqidram. Licensed under the Apache License, Version 2.0 (see LICENSE).
package com.sqidram.barkousframework.archunit.bad.domain.aggregate;

import com.sqidram.barkousframework.archunit.bad.application.MutableCommand;

/** In a sub-package of the domain ring, and still depends on the application ring. */
public class Order {
    private final MutableCommand source = new MutableCommand();

    MutableCommand source() {
        return source;
    }
}
