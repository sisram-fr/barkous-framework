// Copyright (c) 2025-2026 sqidram. Licensed under the Apache License, Version 2.0 (see LICENSE).
package com.sqidram.barkousframework.security.authentication;

import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import com.sqidram.barkousframework.kernel.security.UserDirectory;
import com.sqidram.barkousframework.kernel.security.UserProfile;
import java.time.Duration;
import java.util.Optional;

/**
 * Keeps the profiles returned by a {@link UserDirectory} for a short time, so the directory is not
 * called on every request. Unknown users are not cached.
 */
public class CachingUserDirectory implements UserDirectory {

    private final UserDirectory delegate;
    private final Cache<String, UserProfile> cache;

    public CachingUserDirectory(UserDirectory delegate, Duration ttl, long maxSize) {
        this.delegate = delegate;
        this.cache = Caffeine.newBuilder().expireAfterWrite(ttl).maximumSize(maxSize).build();
    }

    @Override
    public Optional<UserProfile> findByUsername(String username) {
        UserProfile cached = cache.getIfPresent(username);
        if (cached != null) {
            return Optional.of(cached);
        }
        Optional<UserProfile> profile = delegate.findByUsername(username);
        profile.ifPresent(found -> cache.put(username, found));
        return profile;
    }
}
