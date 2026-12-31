// Copyright (c) 2025-2026 sqidram. Licensed under the Apache License, Version 2.0 (see LICENSE).
package com.sqidram.barkousframework.kernel.cqrs;

/**
 * A request to change the state of the application, for example {@code EnrollStudentCommand}.
 *
 * <p>Write commands as records named after the intent. A command has exactly one {@link
 * CommandHandler}, which runs in a transaction.
 *
 * @param <R> what the handler returns, often the identifier of the created aggregate, or {@link
 *     Void}
 */
public interface Command<R> {}
