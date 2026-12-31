// Copyright (c) 2025-2026 sqidram. Licensed under the Apache License, Version 2.0 (see LICENSE).
package com.sqidram.example.student.internal.application.query;

import com.sqidram.barkousframework.kernel.cqrs.QueryHandler;
import com.sqidram.barkousframework.kernel.search.QueryableAttribute;
import com.sqidram.example.student.internal.application.port.StudentReadModel;
import java.util.List;
import org.springframework.stereotype.Service;

/** Answers {@link GetStudentSearchFieldsQuery}, through the {@link StudentReadModel}. */
@Service
class GetStudentSearchFieldsHandler
        implements QueryHandler<GetStudentSearchFieldsQuery, List<QueryableAttribute>> {

    private final StudentReadModel readModel;

    GetStudentSearchFieldsHandler(StudentReadModel readModel) {
        this.readModel = readModel;
    }

    @Override
    public List<QueryableAttribute> handle(GetStudentSearchFieldsQuery query) {
        return readModel.searchFields();
    }
}
