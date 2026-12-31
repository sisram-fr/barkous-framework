// Copyright (c) 2025-2026 sqidram. Licensed under the Apache License, Version 2.0 (see LICENSE).
package com.sqidram.barkousframework.archunit.good.application;

import com.sqidram.barkousframework.kernel.search.Queryable;
import org.jmolecules.architecture.cqrs.QueryModel;

/** A read model: it carries the search contract. */
@QueryModel
public record OrderView(String id, @Queryable String customer) {}
