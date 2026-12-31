// Copyright (c) 2025-2026 sqidram. Licensed under the Apache License, Version 2.0 (see LICENSE).
package com.sqidram.example.student.internal.persistence.adapter;

import com.sqidram.barkousframework.data.JpaSearchFactory;
import com.sqidram.barkousframework.kernel.paging.PageQuery;
import com.sqidram.barkousframework.kernel.paging.PagedResult;
import com.sqidram.barkousframework.kernel.search.QueryableAttribute;
import com.sqidram.barkousframework.kernel.search.Searcher;
import com.sqidram.example.student.domain.aggregate.StudentId;
import com.sqidram.example.student.internal.application.port.StudentReadModel;
import com.sqidram.example.student.internal.application.response.StudentView;
import com.sqidram.example.student.internal.persistence.entity.StudentEntity;
import com.sqidram.example.student.internal.persistence.repository.StudentJpaRepository;
import java.util.List;
import java.util.Optional;
import org.jmolecules.architecture.hexagonal.SecondaryAdapter;
import org.jspecify.annotations.Nullable;
import org.springframework.stereotype.Component;

/**
 * Reads the student table directly into views, with the Barkous search. The search contract is
 * {@link StudentView}; the table only answers it.
 */
@SecondaryAdapter
@Component
class StudentReadModelAdapter implements StudentReadModel {

    private final StudentJpaRepository repository;
    private final Searcher<StudentEntity> search;

    StudentReadModelAdapter(StudentJpaRepository repository, JpaSearchFactory searches) {
        this.repository = repository;
        this.search = searches.searcher(StudentView.class, repository, StudentEntity.class);
    }

    @Override
    public Optional<StudentView> findById(StudentId id) {
        return repository.findById(id.value()).map(StudentReadModelAdapter::toView);
    }

    @Override
    public PagedResult<StudentView> search(@Nullable String filter, PageQuery pageQuery) {
        return search.search(filter, pageQuery).map(StudentReadModelAdapter::toView);
    }

    @Override
    public List<QueryableAttribute> searchFields() {
        return search.attributes();
    }

    private static StudentView toView(StudentEntity entity) {
        return new StudentView(
                entity.getId(), entity.getName(), entity.getEmail(), entity.getEnrolledOn());
    }
}
