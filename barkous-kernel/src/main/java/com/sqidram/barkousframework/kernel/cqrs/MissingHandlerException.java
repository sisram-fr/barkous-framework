package com.sqidram.barkousframework.kernel.cqrs;

/** No handler is declared for a command or a query. This is a programming error. */
public class MissingHandlerException extends RuntimeException {

    public MissingHandlerException(Class<?> messageType) {
        super("No handler is declared for " + messageType.getName());
    }
}
