// Copyright (c) 2025-2026 sqidram. Licensed under the Apache License, Version 2.0 (see LICENSE).
package com.sqidram.barkousframework.data.neo4j;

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
import org.springframework.boot.data.neo4j.test.autoconfigure.DataNeo4jTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.data.neo4j.core.Neo4jOperations;
import org.springframework.data.neo4j.core.schema.Id;
import org.springframework.data.neo4j.core.schema.Node;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.neo4j.Neo4jContainer;

/** The contract on a real Neo4j server. */
@DataNeo4jTest
@ImportAutoConfiguration(BarkousNeo4jSearchAutoConfiguration.class)
@Testcontainers(disabledWithoutDocker = true)
class Neo4jContractTest extends SearchBackendContract<Neo4jContractTest.BookNode> {

    @Container @ServiceConnection
    static final Neo4jContainer NEO4J = new Neo4jContainer("neo4j:5.26").withoutAuthentication();

    @Node("Book")
    record BookNode(
            @Id String id,
            String title,
            Integer pages,
            LocalDate published,
            Genre genre,
            Boolean available) {}

    record ThroughARelationship(@Queryable(path = "author.name") String author) {}

    @Autowired private Neo4jOperations operations;
    @Autowired private Neo4jSearchFactory searches;

    @Override
    protected void store(List<Book> books) {
        operations.deleteAll(BookNode.class);
        operations.saveAll(
                books.stream()
                        .map(book ->
                                new BookNode(
                                        UUID.randomUUID().toString(),
                                        book.title(),
                                        book.pages(),
                                        book.published(),
                                        book.genre(),
                                        book.available()))
                        .toList());
    }

    @Override
    protected Searcher<BookNode> searcher() {
        return searches.searcher(BookView.class, BookNode.class);
    }

    @Override
    protected String titleOf(BookNode stored) {
        return stored.title();
    }

    @Test
    void aPathThroughARelationshipStopsAtStartup() {
        assertThatThrownBy(() -> searches.searcher(ThroughARelationship.class, BookNode.class))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("ThroughARelationship.author")
                .hasMessageContaining("relationship");
    }
}
