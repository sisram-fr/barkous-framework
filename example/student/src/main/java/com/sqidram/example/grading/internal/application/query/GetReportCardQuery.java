// Copyright (c) 2025-2026 sqidram. Licensed under the Apache License, Version 2.0 (see LICENSE).
package com.sqidram.example.grading.internal.application.query;

import com.sqidram.barkousframework.kernel.cqrs.Query;
import com.sqidram.example.grading.internal.application.response.ReportCardView;
import java.util.UUID;

/** The report card of a student for a term such as {@code 2026-T1}. */
public record GetReportCardQuery(UUID studentId, String term) implements Query<ReportCardView> {}
