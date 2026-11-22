package com.sqidram.barkousframework.archunit.bad.infrastructure;

import org.springframework.data.redis.core.RedisHash;

/** Wrong: a hash outside persistence.hash. */
@RedisHash
public class CartHash {}
