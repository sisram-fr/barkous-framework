// Copyright (c) 2025-2026 sqidram. Licensed under the Apache License, Version 2.0 (see LICENSE).
package com.sqidram.barkousframework.archunit.bad.infrastructure;

import org.springframework.data.neo4j.core.schema.Node;

/** Wrong: a node that does not end with Node. */
@Node
public class CustomerGraph {}
