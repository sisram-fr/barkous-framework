// Copyright (c) 2025-2026 sqidram. Licensed under the Apache License, Version 2.0 (see LICENSE).
package com.sqidram.barkousframework.data.search;

import com.sqidram.barkousframework.data.JpaSearchFactory;
import com.sqidram.barkousframework.kernel.search.Searcher;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.context.annotation.Import;

/** The contract on JPA (H2). */
@DataJpaTest
@Import(JpaSearchFactory.class)
class JpaContractTest extends SearchBackendContract<BookEntity> {

    @Autowired private BookJpaRepository repository;
    @Autowired private JpaSearchFactory searches;

    @Override
    protected void store(List<Book> books) {
        repository.deleteAll();
        repository.saveAll(books.stream().map(BookEntity::new).toList());
    }

    @Override
    protected Searcher<BookEntity> searcher() {
        return searches.searcher(BookView.class, repository, BookEntity.class);
    }

    @Override
    protected String titleOf(BookEntity stored) {
        return stored.getTitle();
    }
}
