// Copyright (c) 2025-2026 sqidram. Licensed under the Apache License, Version 2.0 (see LICENSE).
package com.sqidram.barkousframework.data.search;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assumptions.assumeThat;

import com.sqidram.barkousframework.kernel.paging.CursorPage;
import com.sqidram.barkousframework.kernel.paging.CursorQuery;
import com.sqidram.barkousframework.kernel.paging.PageQuery;
import com.sqidram.barkousframework.kernel.paging.PagedResult;
import com.sqidram.barkousframework.kernel.paging.SortOrder;
import com.sqidram.barkousframework.kernel.search.ComparisonOperator;
import com.sqidram.barkousframework.kernel.search.Queryable;
import com.sqidram.barkousframework.kernel.search.SearchCapabilities;
import com.sqidram.barkousframework.kernel.search.Searcher;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import org.jspecify.annotations.Nullable;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * The behaviour every search backend must have, run on the same books. A test that needs something
 * a backend cannot do is skipped for it, as told by its {@link SearchCapabilities}.
 *
 * <p>The reference is the {@code InMemorySearchBackend} of the kernel: {@code eq} is exact; {@code
 * contains}, {@code startWith} and {@code endWith} ignore case; {@code like} keeps case and its
 * {@code %} and {@code _} wildcards; a condition on a missing value is false, even when negated.
 *
 * @param <T> type of the stored books
 */
public abstract class SearchBackendContract<T> {

    public enum Genre {
        TECH,
        FICTION
    }

    /** A book as the tests see it; each backend stores it in its own type. */
    public record Book(
            String title,
            Integer pages,
            LocalDate published,
            Genre genre,
            @Nullable Boolean available) {}

    /** The search contract shown to clients. */
    public record BookView(
            @Queryable String title,
            @Queryable Integer pages,
            @Queryable LocalDate published,
            @Queryable Genre genre,
            @Queryable Boolean available) {}

    public static final List<Book> BOOKS =
            List.of(
                    new Book(
                            "Domain-Driven Design",
                            560,
                            LocalDate.of(2003, 8, 30),
                            Genre.TECH,
                            true),
                    new Book("Dune", 412, LocalDate.of(1965, 8, 1), Genre.FICTION, true),
                    new Book("Dune Messiah", 256, LocalDate.of(1969, 10, 15), Genre.FICTION, false),
                    new Book("Code_Book", 120, LocalDate.of(2020, 1, 1), Genre.TECH, null),
                    new Book("Refactoring", 448, LocalDate.of(1999, 7, 8), Genre.TECH, true));

    private Searcher<T> search;

    /** Removes every book, then stores these ones. */
    protected abstract void store(List<Book> books);

    /** The searcher of {@link BookView} on the stored books. */
    protected abstract Searcher<T> searcher();

    protected abstract String titleOf(T stored);

    @BeforeEach
    void storeTheBooks() {
        store(BOOKS);
        search = searcher();
    }

    private SearchCapabilities capabilities() {
        return search.capabilities();
    }

    private void assumeOperator(ComparisonOperator operator) {
        assumeThat(capabilities().operators()).contains(operator);
    }

    /** The titles of every book matching the query, read with a cursor. */
    protected List<String> titles(String filter) {
        List<String> titles = new ArrayList<>();
        CursorPage<T> page = search.scroll(filter, CursorQuery.first(100));
        page.content().forEach(book -> titles.add(titleOf(book)));
        assertThat(page.hasNext()).isFalse();
        return titles;
    }

    @Test
    void equalsIsExactAndKeepsCase() {
        assertThat(titles("title:eq:Dune")).containsExactly("Dune");
        assertThat(titles("title:eq:dune")).isEmpty();
    }

    @Test
    void equalsWorksOnEnumsAndBooleans() {
        assertThat(titles("genre:eq:FICTION")).containsExactlyInAnyOrder("Dune", "Dune Messiah");
        assertThat(titles("available:eq:false")).containsExactly("Dune Messiah");
    }

    @Test
    void conditionsAreJoinedWithAnd() {
        assertThat(titles("genre:eq:FICTION,available:eq:true")).containsExactly("Dune");
    }

    @Test
    void numbersAndDatesAreCompared() {
        assumeOperator(ComparisonOperator.GREATER_OR_EQUAL);
        assertThat(titles("pages:gte:448"))
                .containsExactlyInAnyOrder("Domain-Driven Design", "Refactoring");
        assertThat(titles("pages:lt:200")).containsExactly("Code_Book");
        assertThat(titles("published:gt:2000-01-01"))
                .containsExactlyInAnyOrder("Domain-Driven Design", "Code_Book");
        assertThat(titles("published:lte:1965-08-01")).containsExactly("Dune");
    }

    @Test
    void textOperatorsIgnoreCase() {
        assumeOperator(ComparisonOperator.CONTAINS);
        assertThat(titles("title:contains:DUNE")).containsExactlyInAnyOrder("Dune", "Dune Messiah");
        assertThat(titles("title:startWith:dom")).containsExactly("Domain-Driven Design");
        assertThat(titles("title:endWith:SIAH")).containsExactly("Dune Messiah");
    }

    @Test
    void wildcardsArePlainTextExceptInLike() {
        assumeOperator(ComparisonOperator.CONTAINS);
        assertThat(titles("title:contains:_")).containsExactly("Code_Book");
        assertThat(titles("title:startWith:code_b")).containsExactly("Code_Book");
        assertThat(titles("title:contains:e_b")).containsExactly("Code_Book");
        assertThat(titles("title:contains:%")).isEmpty();
    }

    @Test
    void likeKeepsCaseAndItsWildcard() {
        assumeOperator(ComparisonOperator.LIKE);
        assertThat(titles("title:like:D_ne")).containsExactlyInAnyOrder("Dune", "Dune Messiah");
        assertThat(titles("title:like:d_ne")).isEmpty();
        assertThat(titles("title:like:ain-Dr")).containsExactly("Domain-Driven Design");
        assertThat(titles("title:like:Dom%Design")).containsExactly("Domain-Driven Design");
    }

    @Test
    void aValueMayHoldDotsAndAtSigns() {
        assertThat(titles("title:eq:dune@example.org")).isEmpty();
    }

    @Test
    void conditionsAreJoinedWithOrFromLeftToRight() {
        assumeThat(capabilities().or()).isTrue();
        assertThat(titles("title:eq:Dune,title:eq:Refactoring:or"))
                .containsExactlyInAnyOrder("Dune", "Refactoring");
        // (FICTION or TECH) and available: left to right, not "FICTION or (TECH and available)"
        assertThat(titles("genre:eq:FICTION,genre:eq:TECH:or,available:eq:false"))
                .containsExactly("Dune Messiah");
    }

    @Test
    void aNegatedConditionNeverMatchesAMissingValue() {
        assumeThat(capabilities().not()).isTrue();
        assertThat(titles("genre:eq:FICTION,available:eq:false:andNot")).containsExactly("Dune");
        // Code_Book has no availability: "not available" is not true for it
        assertThat(titles("genre:eq:TECH,available:eq:true:andNot")).isEmpty();
    }

    @Test
    void anUnpagedListNeedsACondition() {
        assertThat(search.list("genre:eq:FICTION"))
                .extracting(this::titleOf)
                .containsExactlyInAnyOrder("Dune", "Dune Messiah");
    }

    @Test
    void pagesAreSortedAndCounted() {
        assumeThat(capabilities().sort() && capabilities().total()).isTrue();
        PagedResult<T> first = search.search("", PageQuery.of(0, 2, SortOrder.desc("pages")));
        assertThat(first.content())
                .extracting(this::titleOf)
                .containsExactly("Domain-Driven Design", "Refactoring");
        assertThat(first.page().totalElements()).isEqualTo(5);
        assertThat(first.page().totalPages()).isEqualTo(3);

        PagedResult<T> second = search.search("", PageQuery.of(1, 2, SortOrder.desc("pages")));
        assertThat(second.content())
                .extracting(this::titleOf)
                .containsExactly("Dune", "Dune Messiah");
    }

    @Test
    void aCursorReadsEveryBookOnce() {
        List<String> titles = new ArrayList<>();
        int pages = 0;
        CursorPage<T> page = search.scroll("", CursorQuery.first(2));
        while (true) {
            pages++;
            page.content().forEach(book -> titles.add(titleOf(book)));
            if (!page.hasNext()) {
                break;
            }
            page = search.scroll("", CursorQuery.after(page.next(), 2));
        }
        assertThat(titles)
                .containsExactlyInAnyOrderElementsOf(BOOKS.stream().map(Book::title).toList());
        assertThat(pages).isBetween(3, 4);
    }

    @Test
    void autocompleteListsDistinctValuesWithAPrefix() {
        assumeThat(capabilities().distinctValues()).isTrue();
        PagedResult<String> values = search.distinctValues("title", "du", PageQuery.of(0, 10));
        assertThat(values.content()).containsExactly("Dune", "Dune Messiah");
        assertThat(values.page().totalElements()).isEqualTo(2);

        PagedResult<String> second = search.distinctValues("title", null, PageQuery.of(1, 2));
        assertThat(second.content()).containsExactly("Dune", "Dune Messiah");
        assertThat(second.page().totalElements()).isEqualTo(5);
    }
}
