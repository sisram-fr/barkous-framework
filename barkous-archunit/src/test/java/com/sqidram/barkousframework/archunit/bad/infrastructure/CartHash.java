// Copyright (c) 2025-2026 sqidram. Licensed under the Apache License, Version 2.0 (see LICENSE).
package com.sqidram.barkousframework.archunit.bad.infrastructure;

import org.springframework.data.redis.core.RedisHash;

/** Wrong: a hash outside persistence.hash. */
@RedisHash
public class CartHash {}
