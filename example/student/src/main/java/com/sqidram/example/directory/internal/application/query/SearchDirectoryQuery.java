// Copyright (c) 2025-2026 sqidram. Licensed under the Apache License, Version 2.0 (see LICENSE).
package com.sqidram.example.directory.internal.application.query;

import com.sqidram.barkousframework.kernel.cqrs.Query;
import com.sqidram.barkousframework.kernel.paging.PageQuery;
import com.sqidram.barkousframework.kernel.paging.PagedResult;
import com.sqidram.example.directory.internal.application.response.StudentCardView;
import org.jspecify.annotations.Nullable;

/** One page of student cards matching a search query; all the cards without a filter. */
public record SearchDirectoryQuery(@Nullable String filter, PageQuery pageQuery)
        implements Query<PagedResult<StudentCardView>> {}
