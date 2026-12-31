// Copyright (c) 2025-2026 sqidram. Licensed under the Apache License, Version 2.0 (see LICENSE).
package com.sqidram.example.directory.internal.application.port;

import com.sqidram.barkousframework.kernel.paging.PageQuery;
import com.sqidram.barkousframework.kernel.paging.PagedResult;
import com.sqidram.barkousframework.kernel.search.QueryableAttribute;
import com.sqidram.example.directory.internal.application.response.StudentCardView;
import java.util.List;
import org.jmolecules.architecture.hexagonal.SecondaryPort;
import org.jspecify.annotations.Nullable;

/** Read side of the directory: search the student cards. */
@SecondaryPort
public interface DirectoryReadModel {

    /**
     * @param filter a Barkous search query, such as {@code name:startWith:Al}; all cards when empty
     */
    PagedResult<StudentCardView> search(@Nullable String filter, PageQuery pageQuery);

    /** The fields clients may search and sort on. */
    List<QueryableAttribute> searchFields();
}
