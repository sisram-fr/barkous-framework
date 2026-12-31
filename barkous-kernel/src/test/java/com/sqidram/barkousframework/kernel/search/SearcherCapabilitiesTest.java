// Copyright (c) 2025-2026 sqidram. Licensed under the Apache License, Version 2.0 (see LICENSE).
package com.sqidram.barkousframework.kernel.search;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.sqidram.barkousframework.kernel.paging.CursorPage;
import com.sqidram.barkousframework.kernel.paging.CursorQuery;
import com.sqidram.barkousframework.kernel.paging.PageQuery;
import com.sqidram.barkousframework.kernel.paging.PagedResult;
import com.sqidram.barkousframework.kernel.paging.SortOrder;
import java.util.List;
import org.jspecify.annotations.Nullable;
import org.junit.jupiter.api.Test;

/** A backend that can do little: the searcher refuses early what it cannot run. */
class SearcherCapabilitiesTest {

    record Item(@Queryable String name, @Queryable Integer size) {}

    /** Exact values only, no OR, no NOT, no sorting, no autocomplete: like a key-value store. */
    static class KeyValueBackend implements SearchBackend<Item> {

        @Override
        public String name() {
            return "key-value";
        }

        @Override
        public SearchCapabilities capabilities() {
            return new SearchCapabilities(
                    List.of(ComparisonOperator.EQUALS), false, false, false, false, true);
        }

        @Override
        public PagedResult<Item> search(SearchQuery query, PageQuery page) {
            return PagedResult.of(List.of(), page, 0);
        }

        @Override
        public List<Item> list(SearchQuery query) {
            return List.of();
        }

        @Override
        public PagedResult<String> distinctValues(
                SearchField field, @Nullable String prefix, PageQuery page) {
            throw new AssertionError("never called");
        }
    }

    /** Like a wide-column store: no total, results are read with a cursor of its own. */
    static class CursorOnlyBackend extends KeyValueBackend {

        @Override
        public SearchCapabilities capabilities() {
            return new SearchCapabilities(
                    List.of(ComparisonOperator.EQUALS), false, false, false, false, false);
        }

        @Override
        public CursorPage<Item> scroll(SearchQuery query, CursorQuery cursor) {
            return new CursorPage<>(List.of(new Item("box", 2)), "storage-cursor");
        }
    }

    private final Searcher<Item> search =
            new Searcher<>(
                    SearchSchema.of(Item.class), new KeyValueBackend(), SearchLimits::defaults);

    @Test
    void theClientsOnlySeeWhatTheBackendCanRun() {
        assertThat(search.attributes())
                .allSatisfy(attribute -> {
                    assertThat(attribute.operators()).containsExactly("eq");
                    assertThat(attribute.sortable()).isFalse();
                });
    }

    @Test
    void aQueryTheBackendCannotRunIsABadRequest() {
        PageQuery page = PageQuery.of(0, 10);

        assertThat(search.search("name:eq:box", page).content()).isEmpty();
        assertThatThrownBy(() -> search.search("name:contains:box", page))
                .isInstanceOf(InvalidSearchQueryException.class);
        assertThatThrownBy(() -> search.search("name:eq:box,size:eq:2:or", page))
                .isInstanceOf(InvalidSearchQueryException.class);
        assertThatThrownBy(() -> search.search("name:eq:box:andNot", page))
                .isInstanceOf(InvalidSearchQueryException.class);
        assertThatThrownBy(() -> search.search("", PageQuery.of(0, 10, SortOrder.asc("name"))))
                .isInstanceOf(InvalidSearchQueryException.class);
        assertThatThrownBy(() -> search.distinctValues("name", "b", page))
                .isInstanceOf(InvalidSearchQueryException.class);
    }

    @Test
    void aBackendWithoutTotalIsReadWithItsOwnCursor() {
        Searcher<Item> cursorOnly =
                new Searcher<>(
                        SearchSchema.of(Item.class),
                        new CursorOnlyBackend(),
                        SearchLimits::defaults);

        assertThat(cursorOnly.scroll("name:eq:box", CursorQuery.first(10)).next())
                .isEqualTo("storage-cursor");
        assertThatThrownBy(() -> cursorOnly.search("name:eq:box", PageQuery.of(0, 10)))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("scroll");
    }
}
