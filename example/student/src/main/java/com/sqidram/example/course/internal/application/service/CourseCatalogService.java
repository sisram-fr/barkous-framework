// Copyright (c) 2025-2026 sqidram. Licensed under the Apache License, Version 2.0 (see LICENSE).
package com.sqidram.example.course.internal.application.service;

import com.sqidram.example.course.CourseCatalog;
import com.sqidram.example.course.internal.persistence.entity.CourseEntity;
import com.sqidram.example.course.internal.persistence.repository.CourseRepository;
import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** The {@link CourseCatalog} of the course module, read from the course table. */
@Service
@Transactional(readOnly = true)
class CourseCatalogService implements CourseCatalog {

    private final CourseRepository repository;

    CourseCatalogService(CourseRepository repository) {
        this.repository = repository;
    }

    @Override
    public Optional<CourseSummary> find(long id) {
        return repository.findById(id).map(CourseCatalogService::toSummary);
    }

    @Override
    public List<CourseSummary> findAll(Collection<Long> ids) {
        return repository.findAllById(ids).stream().map(CourseCatalogService::toSummary).toList();
    }

    private static CourseSummary toSummary(CourseEntity course) {
        return new CourseSummary(
                Objects.requireNonNull(course.getId()),
                course.getCode(),
                course.getTitle(),
                course.getCredits());
    }
}
