// Copyright (c) 2025-2026 sqidram. Licensed under the Apache License, Version 2.0 (see LICENSE).
package com.sqidram.example.directory.internal.application.query;

import com.sqidram.barkousframework.kernel.cqrs.QueryHandler;
import com.sqidram.barkousframework.kernel.search.QueryableAttribute;
import com.sqidram.example.directory.internal.application.port.DirectoryReadModel;
import java.util.List;
import org.springframework.stereotype.Service;

/** Answers {@link GetDirectorySearchFieldsQuery}, through the {@link DirectoryReadModel}. */
@Service
class GetDirectorySearchFieldsHandler
        implements QueryHandler<GetDirectorySearchFieldsQuery, List<QueryableAttribute>> {

    private final DirectoryReadModel readModel;

    GetDirectorySearchFieldsHandler(DirectoryReadModel readModel) {
        this.readModel = readModel;
    }

    @Override
    public List<QueryableAttribute> handle(GetDirectorySearchFieldsQuery query) {
        return readModel.searchFields();
    }
}
