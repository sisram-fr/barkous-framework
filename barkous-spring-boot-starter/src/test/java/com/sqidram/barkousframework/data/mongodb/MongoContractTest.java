// Copyright (c) 2025-2026 sqidram. Licensed under the Apache License, Version 2.0 (see LICENSE).
package com.sqidram.barkousframework.data.mongodb;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.sqidram.barkousframework.data.search.SearchBackendContract;
import com.sqidram.barkousframework.kernel.search.Queryable;
import com.sqidram.barkousframework.kernel.search.Searcher;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.ImportAutoConfiguration;
import org.springframework.boot.data.mongodb.test.autoconfigure.DataMongoTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.MongoOperations;
import org.springframework.data.mongodb.core.mapping.Document;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.mongodb.MongoDBContainer;

/** The contract on a real MongoDB server. */
@DataMongoTest
@ImportAutoConfiguration(BarkousMongoSearchAutoConfiguration.class)
@Testcontainers(disabledWithoutDocker = true)
class MongoContractTest extends SearchBackendContract<MongoContractTest.BookDocument> {

    @Container @ServiceConnection
    static final MongoDBContainer MONGO = new MongoDBContainer("mongo:8.0");

    @Document("books")
    record BookDocument(
            @Id String id,
            String title,
            Integer pages,
            LocalDate published,
            Genre genre,
            Boolean available) {}

    record WrongPath(@Queryable(path = "author") String author) {}

    @Autowired private MongoOperations operations;
    @Autowired private MongoSearchFactory searches;

    @Override
    protected void store(List<Book> books) {
        operations.dropCollection(BookDocument.class);
        books.forEach(book ->
                operations.insert(
                        new BookDocument(
                                UUID.randomUUID().toString(),
                                book.title(),
                                book.pages(),
                                book.published(),
                                book.genre(),
                                book.available())));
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
    void aPathThatDoesNotExistStopsAtStartup() {
        assertThatThrownBy(() -> searches.searcher(WrongPath.class, BookDocument.class))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("WrongPath.author")
                .hasMessageContaining("MongoDB");
    }
}
