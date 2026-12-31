// Copyright (c) 2025-2026 sqidram. Licensed under the Apache License, Version 2.0 (see LICENSE).
package com.sqidram.barkousframework.cqrs;

import com.sqidram.barkousframework.kernel.cqrs.MissingHandlerException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.springframework.aop.support.AopUtils;
import org.springframework.core.ResolvableType;

/**
 * Finds the handler of each message type from the generic type of the handler class.
 *
 * @param <H> handler type ({@code CommandHandler} or {@code QueryHandler})
 */
final class HandlerRegistry<H> {

    private final Map<Class<?>, H> handlers = new HashMap<>();

    /**
     * @throws IllegalStateException when the message type of a handler cannot be found (a lambda
     *     bean) or when two handlers handle the same message type
     */
    HandlerRegistry(Class<?> handlerType, List<H> beans) {
        for (H handler : beans) {
            Class<?> handlerClass = AopUtils.getTargetClass(handler);
            Class<?> messageType =
                    ResolvableType.forClass(handlerClass).as(handlerType).resolveGeneric(0);
            if (messageType == null) {
                throw new IllegalStateException(
                        "Cannot find the message type of "
                                + handlerClass.getName()
                                + ": declare the handler as a class implementing "
                                + handlerType.getSimpleName()
                                + "<YourMessage, Result>");
            }
            H previous = handlers.putIfAbsent(messageType, handler);
            if (previous != null) {
                throw new IllegalStateException(
                        "Two handlers for "
                                + messageType.getName()
                                + ": "
                                + AopUtils.getTargetClass(previous).getName()
                                + " and "
                                + handlerClass.getName());
            }
        }
    }

    H handlerOf(Class<?> messageType) {
        H handler = handlers.get(messageType);
        if (handler == null) {
            throw new MissingHandlerException(messageType);
        }
        return handler;
    }

    int size() {
        return handlers.size();
    }
}
