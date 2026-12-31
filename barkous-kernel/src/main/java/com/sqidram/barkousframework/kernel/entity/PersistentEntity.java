// Copyright (c) 2025-2026 sqidram. Licensed under the Apache License, Version 2.0 (see LICENSE).
package com.sqidram.barkousframework.kernel.entity;

import java.io.Serializable;

/**
 * An entity stored by the ready-made CRUD ({@code CrudService}).
 *
 * <p>It only says that the object has an identifier. It is not a DDD aggregate: for a core domain,
 * extend {@code BaseAggregateRoot} instead.
 *
 * @param <ID> identifier type
 */
public interface PersistentEntity<ID extends Serializable> extends Identifiable<ID> {}
