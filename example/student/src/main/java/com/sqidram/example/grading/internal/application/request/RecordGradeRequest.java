package com.sqidram.example.grading.internal.application.request;

import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

/** Body of a new grade. The domain checks the grade itself (0 to 20, two decimals). */
public record RecordGradeRequest(@NotNull Long courseId, @NotNull BigDecimal grade) {}
