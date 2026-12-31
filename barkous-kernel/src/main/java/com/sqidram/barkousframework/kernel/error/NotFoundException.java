// Copyright (c) 2025-2026 sqidram. Licensed under the Apache License, Version 2.0 (see LICENSE).
package com.sqidram.barkousframework.kernel.error;

/** The requested object does not exist. Answered with a 404 by the web feature. */
public class NotFoundException extends DomainException {

    public NotFoundException(String message) {
        super(message, AlertLevel.ERROR);
    }

    /** For example {@code NotFoundException.of("Student", id)}. */
    public static NotFoundException of(String type, Object id) {
        return new NotFoundException(type + " " + id + " does not exist");
    }
}
