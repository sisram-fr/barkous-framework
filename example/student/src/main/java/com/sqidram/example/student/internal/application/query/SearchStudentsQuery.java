// Copyright (c) 2025-2026 sqidram. Licensed under the Apache License, Version 2.0 (see LICENSE).
package com.sqidram.example.student.internal.application.query;

import com.sqidram.barkousframework.kernel.cqrs.Query;
import com.sqidram.barkousframework.kernel.paging.PageQuery;
import com.sqidram.barkousframework.kernel.paging.PagedResult;
import com.sqidram.example.student.internal.application.response.StudentView;
import org.jspecify.annotations.Nullable;

/** One page of students matching a search query; all the students without a filter. */
public record SearchStudentsQuery(@Nullable String filter, PageQuery pageQuery)
        implements Query<PagedResult<StudentView>> {}
