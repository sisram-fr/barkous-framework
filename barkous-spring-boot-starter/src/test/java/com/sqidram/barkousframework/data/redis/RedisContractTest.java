// Copyright (c) 2025-2026 sqidram. Licensed under the Apache License, Version 2.0 (see LICENSE).
package com.sqidram.barkousframework.data.redis;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.sqidram.barkousframework.data.search.SearchBackendContract;
import com.sqidram.barkousframework.kernel.paging.PageQuery;
import com.sqidram.barkousframework.kernel.paging.PagedResult;
import com.sqidram.barkousframework.kernel.search.InvalidSearchQueryException;
import com.sqidram.barkousframework.kernel.search.Queryable;
import com.sqidram.barkousframework.kernel.search.Searcher;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.ImportAutoConfiguration;
import org.springframework.boot.data.redis.test.autoconfigure.DataRedisTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.data.annotation.Id;
import org.springframework.data.redis.core.RedisHash;
import org.springframework.data.redis.core.RedisKeyValueTemplate;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.index.Indexed;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

/** The contract on a real Redis server: exact values of indexed properties only. */
@DataRedisTest
@ImportAutoConfiguration(BarkousRedisSearchAutoConfiguration.class)
@Testcontainers(disabledWithoutDocker = true)
class RedisContractTest extends SearchBackendContract<RedisContractTest.BookHash> {

    @Container
    @ServiceConnection(name = "redis")
    static final GenericContainer<?> REDIS =
            new GenericContainer<>("redis:8.0").withExposedPorts(6379);

    @RedisHash("books")
    record BookHash(
            @Id String id,
            @Indexed String title,
            @Indexed Integer pages,
            @Indexed LocalDate published,
            @Indexed Genre genre,
            @Indexed Boolean available,
            String summary) {}

    record NotIndexed(@Queryable String summary) {}

    @Autowired private RedisKeyValueTemplate template;
    @Autowired private StringRedisTemplate redis;
    @Autowired private RedisSearchFactory searches;

    @Override
    protected void store(List<Book> books) {
        redis.execute(
                connection -> {
                    connection.serverCommands().flushDb();
                    return null;
                },
                true);
        books.forEach(book -> {
            String id = UUID.randomUUID().toString();
            template.insert(
                    id,
                    new BookHash(
                            id,
                            book.title(),
                            book.pages(),
                            book.published(),
                            book.genre(),
                            book.available(),
                            "A book"));
        });
    }

    @Override
    protected Searcher<BookHash> searcher() {
        return searches.searcher(BookView.class, BookHash.class);
    }

    @Override
    protected String titleOf(BookHash stored) {
        return stored.title();
    }

    @Test
    void aPropertyWithoutIndexStopsAtStartup() {
        assertThatThrownBy(() -> searches.searcher(NotIndexed.class, BookHash.class))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("NotIndexed.summary")
                .hasMessageContaining("@Indexed");
    }

    @Test
    void pagesAreCountedButNotSorted() {
        Searcher<BookHash> search = searcher();
        PagedResult<BookHash> page = search.search("genre:eq:TECH", PageQuery.of(0, 2));
        assertThat(page.content()).hasSize(2);
        assertThat(page.page().totalElements()).isEqualTo(3);
        assertThatThrownBy(() -> search.search("title:startWith:Du", PageQuery.of(0, 2)))
                .isInstanceOf(InvalidSearchQueryException.class);
    }
}
