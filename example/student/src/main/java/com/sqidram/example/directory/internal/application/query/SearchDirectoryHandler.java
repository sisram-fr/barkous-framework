// Copyright (c) 2025-2026 sqidram. Licensed under the Apache License, Version 2.0 (see LICENSE).
package com.sqidram.example.directory.internal.application.query;

import com.sqidram.barkousframework.kernel.cqrs.QueryHandler;
import com.sqidram.barkousframework.kernel.paging.PagedResult;
import com.sqidram.example.directory.internal.application.port.DirectoryReadModel;
import com.sqidram.example.directory.internal.application.response.StudentCardView;
import org.springframework.stereotype.Service;

/** Answers {@link SearchDirectoryQuery}, through the {@link DirectoryReadModel}. */
@Service
class SearchDirectoryHandler
        implements QueryHandler<SearchDirectoryQuery, PagedResult<StudentCardView>> {

    private final DirectoryReadModel readModel;

    SearchDirectoryHandler(DirectoryReadModel readModel) {
        this.readModel = readModel;
    }

    @Override
    public PagedResult<StudentCardView> handle(SearchDirectoryQuery query) {
        return readModel.search(query.filter(), query.pageQuery());
    }
}
