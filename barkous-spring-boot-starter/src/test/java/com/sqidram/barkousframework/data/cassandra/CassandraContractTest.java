// Copyright (c) 2025-2026 sqidram. Licensed under the Apache License, Version 2.0 (see LICENSE).
package com.sqidram.barkousframework.data.cassandra;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.sqidram.barkousframework.data.search.SearchBackendContract;
import com.sqidram.barkousframework.kernel.paging.CursorQuery;
import com.sqidram.barkousframework.kernel.paging.PageQuery;
import com.sqidram.barkousframework.kernel.search.ComparisonOperator;
import com.sqidram.barkousframework.kernel.search.InvalidSearchQueryException;
import com.sqidram.barkousframework.kernel.search.Queryable;
import com.sqidram.barkousframework.kernel.search.Searcher;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.ImportAutoConfiguration;
import org.springframework.boot.data.cassandra.test.autoconfigure.DataCassandraTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.data.cassandra.core.CassandraOperations;
import org.springframework.data.cassandra.core.mapping.PrimaryKey;
import org.springframework.data.cassandra.core.mapping.Table;
import org.testcontainers.cassandra.CassandraContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

/** The contract on a real Cassandra server: only what a wide-column store can do. */
@DataCassandraTest(
        properties = {
            "spring.cassandra.keyspace-name=barkous",
            "spring.cassandra.request.timeout=30s",
            "spring.cassandra.connection.connect-timeout=30s",
            "spring.cassandra.connection.init-query-timeout=30s",
            "spring.autoconfigure.exclude="
        })
@ImportAutoConfiguration(BarkousCassandraSearchAutoConfiguration.class)
@Testcontainers(disabledWithoutDocker = true)
class CassandraContractTest extends SearchBackendContract<CassandraContractTest.BookRow> {

    @Container @ServiceConnection
    static final CassandraContainer CASSANDRA =
            new CassandraContainer("cassandra:5.0").withInitScript("cassandra/books.cql");

    @Table("books")
    record BookRow(
            @PrimaryKey String id,
            String title,
            Integer pages,
            LocalDate published,
            Genre genre,
            Boolean available,
            String summary) {}

    record NotIndexed(@Queryable String summary) {}

    @Table("editions")
    record EditionRow(@PrimaryKey Integer year, String title) {}

    /** Numbers take gt, lt... by default: not on a partition key. */
    record ByYear(@Queryable Integer year) {}

    record KeyEqualsOnly(@Queryable(operators = ComparisonOperator.EQUALS) String id) {}

    @Autowired private CassandraOperations operations;
    @Autowired private CassandraSearchFactory searches;

    @Override
    protected void store(List<Book> books) {
        operations.truncate(BookRow.class);
        books.forEach(book ->
                operations.insert(
                        new BookRow(
                                UUID.randomUUID().toString(),
                                book.title(),
                                book.pages(),
                                book.published(),
                                book.genre(),
                                book.available(),
                                "A book")));
    }

    @Override
    protected Searcher<BookRow> searcher() {
        return searches.searcher(BookView.class, BookRow.class);
    }

    @Override
    protected String titleOf(BookRow stored) {
        return stored.title();
    }

    @Test
    void aColumnWithoutKeyOrIndexStopsAtStartup() {
        assertThatThrownBy(() -> searches.searcher(NotIndexed.class, BookRow.class))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("NotIndexed.summary")
                .hasMessageContaining("index");
    }

    @Test
    void aPartitionKeyOnlyTakesEquals() {
        assertThatThrownBy(() -> searches.searcher(ByYear.class, EditionRow.class))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("partition key");
        assertThat(searches.searcher(KeyEqualsOnly.class, BookRow.class).attributes())
                .singleElement()
                .satisfies(attribute -> assertThat(attribute.operators()).containsExactly("eq"));
    }

    @Test
    void whatCassandraCannotDoIsRefused() {
        Searcher<BookRow> search = searcher();
        assertThatThrownBy(() -> search.scroll("title:contains:Dune", CursorQuery.first(10)))
                .isInstanceOf(InvalidSearchQueryException.class);
        assertThatThrownBy(() -> search.scroll("", CursorQuery.after("@@", 10)))
                .isInstanceOf(InvalidSearchQueryException.class);
        assertThatThrownBy(() -> search.list("genre:eq:FICTION,genre:eq:TECH:or"))
                .isInstanceOf(InvalidSearchQueryException.class);
        assertThatThrownBy(() -> search.search("", PageQuery.of(0, 10)))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("scroll");
    }
}
