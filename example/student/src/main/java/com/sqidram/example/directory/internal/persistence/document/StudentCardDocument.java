// Copyright (c) 2025-2026 sqidram. Licensed under the Apache License, Version 2.0 (see LICENSE).
package com.sqidram.example.directory.internal.persistence.document;

import java.time.LocalDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.elasticsearch.annotations.DateFormat;
import org.springframework.data.elasticsearch.annotations.Document;
import org.springframework.data.elasticsearch.annotations.Field;
import org.springframework.data.elasticsearch.annotations.FieldType;

/**
 * A student card as stored in Elasticsearch. The searched texts are {@code Keyword} fields: exact
 * values, prefixes and wildcards do not work on an analyzed {@code Text} field.
 */
@Document(indexName = "directory")
public record StudentCardDocument(
        @Id String id,
        @Field(type = FieldType.Keyword) String name,
        @Field(type = FieldType.Keyword) String email,
        @Field(type = FieldType.Date, format = DateFormat.date) LocalDate enrolledOn) {}
