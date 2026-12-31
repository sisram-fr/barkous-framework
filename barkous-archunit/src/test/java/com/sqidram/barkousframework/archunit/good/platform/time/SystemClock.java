// Copyright (c) 2025-2026 sqidram. Licensed under the Apache License, Version 2.0 (see LICENSE).
package com.sqidram.barkousframework.archunit.good.platform.time;

import java.time.Instant;

/** Shared technical code: it only uses Java. */
public class SystemClock {
    public Instant now() {
        return Instant.now();
    }
}
