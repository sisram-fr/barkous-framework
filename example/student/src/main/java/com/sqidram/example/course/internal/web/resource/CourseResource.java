// Copyright (c) 2025-2026 sqidram. Licensed under the Apache License, Version 2.0 (see LICENSE).
package com.sqidram.example.course.internal.web.resource;

import com.sqidram.barkousframework.mapping.RestResource;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.ArrayList;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.jspecify.annotations.Nullable;

/** A course as exchanged with clients. */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CourseResource implements RestResource<Long> {

    private @Nullable Long id;

    @NotBlank
    @Size(max = 20)
    private @Nullable String code;

    @NotBlank private @Nullable String title;

    @NotNull
    @Min(1)
    @Max(30)
    private @Nullable Integer credits;

    @Builder.Default
    @Size(max = 20)
    private List<@NotBlank @Size(max = 100) String> topics = new ArrayList<>();
}
