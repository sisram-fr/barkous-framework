// Copyright (c) 2025-2026 sqidram. Licensed under the Apache License, Version 2.0 (see LICENSE).
package com.sqidram.barkousframework.kernel.cqrs;

/** No handler is declared for a command or a query. This is a programming error. */
public class MissingHandlerException extends RuntimeException {

    public MissingHandlerException(Class<?> messageType) {
        super("No handler is declared for " + messageType.getName());
    }
}
