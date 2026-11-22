package com.sqidram.barkousframework.archunit.good.infrastructure.persistence.document;

import org.springframework.data.elasticsearch.annotations.Document;

/** An order as indexed in Elasticsearch. */
@Document(indexName = "orders")
public class OrderSearchDocument {}
