// Copyright (c) 2025-2026 sqidram. Licensed under the Apache License, Version 2.0 (see LICENSE).
package com.sqidram.example.grading.internal.application.request;

import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

/** Body of a new grade. The domain checks the grade itself (0 to 20, two decimals). */
public record RecordGradeRequest(@NotNull Long courseId, @NotNull BigDecimal grade) {}
