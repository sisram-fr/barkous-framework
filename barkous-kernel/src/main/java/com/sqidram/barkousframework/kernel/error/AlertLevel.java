package com.sqidram.barkousframework.kernel.error;

/** How serious an error is. Shown to clients in each {@link ErrorMessage}. */
public enum AlertLevel {
    INFO,
    WARN,
    ERROR,
    CRITICAL
}
