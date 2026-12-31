// Copyright (c) 2025-2026 sqidram. Licensed under the Apache License, Version 2.0 (see LICENSE).
package com.sqidram.barkousframework.archunit.bad.infrastructure;

import org.springframework.data.mongodb.core.mapping.Document;

/** Wrong: a document named after nothing, outside persistence.document. */
@Document
public class MongoOrders {}
