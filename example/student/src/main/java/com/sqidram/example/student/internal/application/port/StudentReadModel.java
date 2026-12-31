// Copyright (c) 2025-2026 sqidram. Licensed under the Apache License, Version 2.0 (see LICENSE).
package com.sqidram.example.student.internal.application.port;

import com.sqidram.barkousframework.kernel.paging.PageQuery;
import com.sqidram.barkousframework.kernel.paging.PagedResult;
import com.sqidram.barkousframework.kernel.search.QueryableAttribute;
import com.sqidram.example.student.domain.aggregate.StudentId;
import com.sqidram.example.student.internal.application.response.StudentView;
import java.util.List;
import java.util.Optional;
import org.jmolecules.architecture.hexagonal.SecondaryPort;
import org.jspecify.annotations.Nullable;

/** Read side of the students: views, search, and the fields clients may search on. */
@SecondaryPort
public interface StudentReadModel {

    Optional<StudentView> findById(StudentId id);

    /**
     * @param filter a Barkous search query, such as {@code name:startWith:Al}; all students when
     *     empty
     */
    PagedResult<StudentView> search(@Nullable String filter, PageQuery pageQuery);

    List<QueryableAttribute> searchFields();
}
