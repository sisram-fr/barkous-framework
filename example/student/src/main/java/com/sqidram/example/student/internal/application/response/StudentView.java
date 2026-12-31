// Copyright (c) 2025-2026 sqidram. Licensed under the Apache License, Version 2.0 (see LICENSE).
package com.sqidram.example.student.internal.application.response;

import com.sqidram.barkousframework.kernel.search.ComparisonOperator;
import com.sqidram.barkousframework.kernel.search.Queryable;
import java.time.LocalDate;
import java.util.UUID;
import org.jmolecules.architecture.cqrs.QueryModel;

/**
 * A student as shown to readers. Read models are simple records, built for display.
 *
 * <p>It is also the search contract: clients may only search and sort on its {@link Queryable}
 * fields, whatever the storage.
 *
 * @param email exact value or prefix only, and not sortable
 */
@QueryModel
public record StudentView(
        UUID id,
        @Queryable String name,
        @Queryable(
                        operators = {ComparisonOperator.EQUALS, ComparisonOperator.STARTS_WITH},
                        sortable = false)
                String email,
        LocalDate enrolledOn) {}
