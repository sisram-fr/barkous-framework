// Copyright (c) 2025-2026 sqidram. Licensed under the Apache License, Version 2.0 (see LICENSE).
package com.sqidram.example.student.internal.application.query;

import com.sqidram.barkousframework.kernel.cqrs.QueryHandler;
import com.sqidram.barkousframework.kernel.error.NotFoundException;
import com.sqidram.example.student.internal.application.port.StudentReadModel;
import com.sqidram.example.student.internal.application.response.StudentView;
import org.springframework.stereotype.Service;

/** Answers {@link GetStudentQuery}, through the {@link StudentReadModel}. */
@Service
class GetStudentHandler implements QueryHandler<GetStudentQuery, StudentView> {

    private final StudentReadModel readModel;

    GetStudentHandler(StudentReadModel readModel) {
        this.readModel = readModel;
    }

    @Override
    public StudentView handle(GetStudentQuery query) throws NotFoundException {
        return readModel
                .findById(query.studentId())
                .orElseThrow(() -> NotFoundException.of("Student", query.studentId()));
    }
}
