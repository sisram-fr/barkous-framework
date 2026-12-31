// Copyright (c) 2025-2026 sqidram. Licensed under the Apache License, Version 2.0 (see LICENSE).
package com.sqidram.example.directory.internal.application.response;

import com.sqidram.barkousframework.kernel.search.ComparisonOperator;
import com.sqidram.barkousframework.kernel.search.Queryable;
import java.time.LocalDate;
import java.util.UUID;
import org.jmolecules.architecture.cqrs.QueryModel;

/**
 * A student card of the directory. It is also the search contract of the directory: clients may
 * search and sort on its {@link Queryable} fields, whatever the storage behind it.
 *
 * @param email exact value or prefix only
 * @param enrolledOn the day the student was enrolled
 */
@QueryModel
public record StudentCardView(
        UUID id,
        @Queryable String name,
        @Queryable(operators = {ComparisonOperator.EQUALS, ComparisonOperator.STARTS_WITH})
                String email,
        @Queryable LocalDate enrolledOn) {}
