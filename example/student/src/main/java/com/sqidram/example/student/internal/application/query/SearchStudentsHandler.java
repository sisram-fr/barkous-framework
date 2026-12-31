// Copyright (c) 2025-2026 sqidram. Licensed under the Apache License, Version 2.0 (see LICENSE).
package com.sqidram.example.student.internal.application.query;

import com.sqidram.barkousframework.kernel.cqrs.QueryHandler;
import com.sqidram.barkousframework.kernel.paging.PagedResult;
import com.sqidram.example.student.internal.application.port.StudentReadModel;
import com.sqidram.example.student.internal.application.response.StudentView;
import org.springframework.stereotype.Service;

/** Answers {@link SearchStudentsQuery}, through the {@link StudentReadModel}. */
@Service
class SearchStudentsHandler implements QueryHandler<SearchStudentsQuery, PagedResult<StudentView>> {

    private final StudentReadModel readModel;

    SearchStudentsHandler(StudentReadModel readModel) {
        this.readModel = readModel;
    }

    @Override
    public PagedResult<StudentView> handle(SearchStudentsQuery query) {
        return readModel.search(query.filter(), query.pageQuery());
    }
}
