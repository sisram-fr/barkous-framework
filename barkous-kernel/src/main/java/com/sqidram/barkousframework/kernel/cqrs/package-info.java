// Copyright (c) 2025-2026 sqidram. Licensed under the Apache License, Version 2.0 (see LICENSE).
/**
 * Commands and queries (CQRS).
 *
 * <p>The write side changes aggregates with a {@link
 * com.sqidram.barkousframework.kernel.cqrs.Command} and its handler. The read side answers a {@link
 * com.sqidram.barkousframework.kernel.cqrs.Query} with read models. Adapters only see the two
 * buses.
 */
@NullMarked
package com.sqidram.barkousframework.kernel.cqrs;

import org.jspecify.annotations.NullMarked;
