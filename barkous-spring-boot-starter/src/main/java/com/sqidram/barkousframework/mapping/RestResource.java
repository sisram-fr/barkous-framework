// Copyright (c) 2025-2026 sqidram. Licensed under the Apache License, Version 2.0 (see LICENSE).
package com.sqidram.barkousframework.mapping;

import com.sqidram.barkousframework.kernel.entity.Identifiable;
import java.io.Serializable;

/**
 * The representation of an entity exchanged with clients (REST payload, CSV row...).
 *
 * @param <ID> type of the identifier
 */
public interface RestResource<ID extends Serializable> extends Identifiable<ID> {}
