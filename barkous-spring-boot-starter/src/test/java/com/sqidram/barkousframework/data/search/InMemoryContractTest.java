// Copyright (c) 2025-2026 sqidram. Licensed under the Apache License, Version 2.0 (see LICENSE).
package com.sqidram.barkousframework.data.search;

import com.sqidram.barkousframework.kernel.search.InMemorySearchBackend;
import com.sqidram.barkousframework.kernel.search.SearchLimits;
import com.sqidram.barkousframework.kernel.search.SearchSchema;
import com.sqidram.barkousframework.kernel.search.Searcher;
import java.util.ArrayList;
import java.util.List;

/** The reference: the contract holds on the in-memory backend of the kernel. */
class InMemoryContractTest extends SearchBackendContract<SearchBackendContract.Book> {

    private final List<Book> books = new ArrayList<>();

    @Override
    protected void store(List<Book> stored) {
        books.clear();
        books.addAll(stored);
    }

    @Override
    protected Searcher<Book> searcher() {
        return new Searcher<>(
                SearchSchema.of(BookView.class),
                new InMemorySearchBackend<>(Book.class, () -> books),
                SearchLimits::defaults);
    }

    @Override
    protected String titleOf(Book stored) {
        return stored.title();
    }
}
