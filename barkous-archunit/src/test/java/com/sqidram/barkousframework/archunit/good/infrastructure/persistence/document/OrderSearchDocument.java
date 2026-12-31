// Copyright (c) 2025-2026 sqidram. Licensed under the Apache License, Version 2.0 (see LICENSE).
package com.sqidram.barkousframework.archunit.good.infrastructure.persistence.document;

import org.springframework.data.elasticsearch.annotations.Document;

/** An order as indexed in Elasticsearch. */
@Document(indexName = "orders")
public class OrderSearchDocument {}
