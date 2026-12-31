// Copyright (c) 2025-2026 sqidram. Licensed under the Apache License, Version 2.0 (see LICENSE).
package com.sqidram.example.student.internal.application.query;

import com.sqidram.barkousframework.kernel.cqrs.Query;
import com.sqidram.barkousframework.kernel.search.QueryableAttribute;
import java.util.List;

/** The fields clients may search and sort students on. */
public record GetStudentSearchFieldsQuery() implements Query<List<QueryableAttribute>> {}
