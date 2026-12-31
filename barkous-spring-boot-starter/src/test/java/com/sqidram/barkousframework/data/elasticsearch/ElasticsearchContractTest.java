// Copyright (c) 2025-2026 sqidram. Licensed under the Apache License, Version 2.0 (see LICENSE).
package com.sqidram.barkousframework.data.elasticsearch;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.sqidram.barkousframework.data.search.SearchBackendContract;
import com.sqidram.barkousframework.kernel.search.Queryable;
import com.sqidram.barkousframework.kernel.search.Searcher;
import java.time.Duration;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.ImportAutoConfiguration;
import org.springframework.boot.data.elasticsearch.test.autoconfigure.DataElasticsearchTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.data.annotation.Id;
import org.springframework.data.elasticsearch.annotations.DateFormat;
import org.springframework.data.elasticsearch.annotations.Document;
import org.springframework.data.elasticsearch.annotations.Field;
import org.springframework.data.elasticsearch.annotations.FieldType;
import org.springframework.data.elasticsearch.core.ElasticsearchOperations;
import org.testcontainers.elasticsearch.ElasticsearchContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

/** The contract on a real Elasticsearch server. */
@DataElasticsearchTest
@ImportAutoConfiguration(BarkousElasticsearchSearchAutoConfiguration.class)
@Testcontainers(disabledWithoutDocker = true)
class ElasticsearchContractTest
        extends SearchBackendContract<ElasticsearchContractTest.BookDocument> {

    @Container @ServiceConnection
    static final ElasticsearchContainer ELASTICSEARCH =
            new ElasticsearchContainer("docker.elastic.co/elasticsearch/elasticsearch:9.5.6")
                    .withEnv("xpack.security.enabled", "false")
                    .withEnv("ES_JAVA_OPTS", "-Xms512m -Xmx512m")
                    // A busy CI runner may need more than the default 2 minutes
                    .withStartupTimeout(Duration.ofMinutes(5));

    @Document(indexName = "books")
    record BookDocument(
            @Id String id,
            @Field(type = FieldType.Keyword) String title,
            @Field(type = FieldType.Integer) Integer pages,
            @Field(type = FieldType.Date, format = DateFormat.date) LocalDate published,
            @Field(type = FieldType.Keyword) Genre genre,
            @Field(type = FieldType.Boolean) Boolean available,
            @Field(type = FieldType.Text) String summary) {}

    record AnalyzedText(@Queryable String summary) {}

    @Autowired private ElasticsearchOperations operations;
    @Autowired private ElasticsearchSearchFactory searches;

    @Override
    protected void store(List<Book> books) {
        operations.indexOps(BookDocument.class).delete();
        operations.indexOps(BookDocument.class).createWithMapping();
        operations.save(
                books.stream()
                        .map(book ->
                                new BookDocument(
                                        UUID.randomUUID().toString(),
                                        book.title(),
                                        book.pages(),
                                        book.published(),
                                        book.genre(),
                                        book.available(),
                                        "A book"))
                        .toList());
        operations.indexOps(BookDocument.class).refresh();
    }

    @Override
    protected Searcher<BookDocument> searcher() {
        return searches.searcher(BookView.class, BookDocument.class);
    }

    @Override
    protected String titleOf(BookDocument stored) {
        return stored.title();
    }

    @Test
    void anAnalyzedTextFieldStopsAtStartup() {
        assertThatThrownBy(() -> searches.searcher(AnalyzedText.class, BookDocument.class))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("AnalyzedText.summary")
                .hasMessageContaining("Keyword");
    }
}
