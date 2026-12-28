package com.sqidram.barkousframework.archunit.bad.infrastructure;

import org.springframework.data.mongodb.core.mapping.Document;

/** Wrong: a document named after nothing, outside persistence.document. */
@Document
public class MongoOrders {}
