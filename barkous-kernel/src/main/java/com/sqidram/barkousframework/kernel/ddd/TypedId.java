// Copyright (c) 2025-2026 sqidram. Licensed under the Apache License, Version 2.0 (see LICENSE).
package com.sqidram.barkousframework.kernel.ddd;

import org.jmolecules.ddd.types.Identifier;

/**
 * A typed identifier: it wraps a raw value (a {@code UUID}, a {@code Long}...) so that the
 * identifier of one aggregate cannot be mixed up with another one. A record is the easy way:
 *
 * <pre>{@code
 * public record OrderId(UUID value) implements TypedId<UUID> {}
 * }</pre>
 *
 * @param <V> the type of the raw value
 */
public interface TypedId<V> extends Identifier {

    /** The raw value, for persistence and for the API. */
    V value();
}
