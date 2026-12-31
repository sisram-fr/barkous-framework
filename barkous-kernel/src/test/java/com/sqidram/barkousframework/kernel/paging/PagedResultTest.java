// Copyright (c) 2025-2026 sqidram. Licensed under the Apache License, Version 2.0 (see LICENSE).
package com.sqidram.barkousframework.kernel.paging;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.List;
import org.junit.jupiter.api.Test;

class PagedResultTest {

    @Test
    void computesThePagePositionFromTheQuery() {
        PageQuery query = PageQuery.of(1, 20, SortOrder.desc("name"));

        PagedResult<String> page = PagedResult.of(List.of("a", "b"), query, 45);

        assertThat(page.page()).isEqualTo(new PageMetadata(1, 20, 45, 3));
        assertThat(page.page().hasNext()).isTrue();
        assertThat(page.page().hasPrevious()).isTrue();
        assertThat(page.sort()).containsExactly(SortOrder.desc("name"));
    }

    @Test
    void mapKeepsThePosition() {
        PagedResult<Integer> page = PagedResult.of(List.of(1, 2), PageQuery.of(0, 2), 10);

        PagedResult<String> mapped = page.map(i -> "#" + i);

        assertThat(mapped.content()).containsExactly("#1", "#2");
        assertThat(mapped.page()).isEqualTo(page.page());
    }

    @Test
    void pageSizeCanBeCapped() {
        assertThat(PageQuery.of(2, 500).withMaxSize(100)).isEqualTo(PageQuery.of(2, 100));
        assertThat(PageQuery.of(2, 50).withMaxSize(100)).isEqualTo(PageQuery.of(2, 50));
    }

    @Test
    void invalidPageIsRejected() {
        assertThatThrownBy(() -> PageQuery.of(-1, 10)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> PageQuery.of(0, 0)).isInstanceOf(IllegalArgumentException.class);
    }
}
