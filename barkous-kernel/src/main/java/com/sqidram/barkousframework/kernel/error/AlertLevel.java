// Copyright (c) 2025-2026 sqidram. Licensed under the Apache License, Version 2.0 (see LICENSE).
package com.sqidram.barkousframework.kernel.error;

/** How serious an error is. Shown to clients in each {@link ErrorMessage}. */
public enum AlertLevel {
    INFO,
    WARN,
    ERROR,
    CRITICAL
}
