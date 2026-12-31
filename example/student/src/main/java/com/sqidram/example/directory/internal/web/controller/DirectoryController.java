// Copyright (c) 2025-2026 sqidram. Licensed under the Apache License, Version 2.0 (see LICENSE).
package com.sqidram.example.directory.internal.web.controller;

import com.sqidram.barkousframework.kernel.cqrs.QueryBus;
import com.sqidram.barkousframework.kernel.error.DomainException;
import com.sqidram.barkousframework.kernel.paging.PageQuery;
import com.sqidram.barkousframework.kernel.paging.PagedResult;
import com.sqidram.barkousframework.kernel.search.QueryableAttribute;
import com.sqidram.example.directory.internal.application.query.GetDirectorySearchFieldsQuery;
import com.sqidram.example.directory.internal.application.query.SearchDirectoryQuery;
import com.sqidram.example.directory.internal.application.response.StudentCardView;
import java.util.List;
import org.jmolecules.architecture.hexagonal.PrimaryAdapter;
import org.jspecify.annotations.Nullable;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** Directory REST API, read only; it needs a valid token. Searches run on Elasticsearch. */
@PrimaryAdapter
@RestController
@RequestMapping("/api/v1/directory")
public class DirectoryController {

    private final QueryBus queries;

    public DirectoryController(QueryBus queries) {
        this.queries = queries;
    }

    /** {@code ?q=name:startWith:Al&page=0&size=20&sort=name,desc}; all cards without {@code q}. */
    @GetMapping
    public PagedResult<StudentCardView> search(
            @RequestParam(name = "q", required = false) @Nullable String filter,
            PageQuery pageQuery)
            throws DomainException {
        return queries.ask(new SearchDirectoryQuery(filter, pageQuery));
    }

    @GetMapping("/search-fields")
    public List<QueryableAttribute> searchFields() throws DomainException {
        return queries.ask(new GetDirectorySearchFieldsQuery());
    }
}
