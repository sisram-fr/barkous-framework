// Copyright (c) 2025-2026 sqidram. Licensed under the Apache License, Version 2.0 (see LICENSE).
package com.sqidram.barkousframework.kernel.entity;

import java.io.Serializable;
import org.jspecify.annotations.Nullable;

/**
 * An object with an identifier. The identifier is {@code null} until the object is stored.
 *
 * @param <ID> identifier type
 */
public interface Identifiable<ID extends Serializable> extends Serializable {

    @Nullable ID getId();

    void setId(@Nullable ID id);
}
