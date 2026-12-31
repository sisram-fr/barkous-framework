// Copyright (c) 2025-2026 sqidram. Licensed under the Apache License, Version 2.0 (see LICENSE).
package com.sqidram.barkousframework.kernel.cqrs;

/**
 * A request to read data, without changing anything, for example {@code SearchStudents}.
 *
 * <p>Write queries as records. A query has exactly one {@link QueryHandler}, which runs in a
 * read-only transaction and usually returns read models (views), not aggregates.
 *
 * @param <R> what the handler returns
 */
public interface Query<R> {}
