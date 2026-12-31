// Copyright (c) 2025-2026 sqidram. Licensed under the Apache License, Version 2.0 (see LICENSE).
package com.sqidram.example.course.internal.application.service;

import com.sqidram.barkousframework.data.JpaCrudService;
import com.sqidram.barkousframework.data.JpaSearchFactory;
import com.sqidram.barkousframework.kernel.error.AlertLevel;
import com.sqidram.barkousframework.kernel.error.DomainException;
import com.sqidram.barkousframework.kernel.error.ErrorMessage;
import com.sqidram.example.course.CourseDeletionCheck;
import com.sqidram.example.course.internal.persistence.entity.CourseEntity;
import com.sqidram.example.course.internal.persistence.repository.CourseRepository;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import org.springframework.stereotype.Service;

/**
 * Create, read, update and search courses, all inherited from {@link JpaCrudService}, which also
 * opens the transactions. A course is only deleted when no other module still needs it.
 */
@Service
public class CourseService extends JpaCrudService<CourseRepository, CourseEntity, Long> {

    private final List<CourseDeletionCheck> deletionChecks;

    CourseService(
            CourseRepository repository,
            JpaSearchFactory searches,
            List<CourseDeletionCheck> deletionChecks) {
        super(repository, searches);
        this.deletionChecks = List.copyOf(deletionChecks);
    }

    /** The topics are lazy, and {@code CourseResource} shows them. */
    @Override
    protected Set<String> fetchedRelations() {
        return Set.of("topics");
    }

    /**
     * Deletes the course when every {@link CourseDeletionCheck} agrees.
     *
     * @throws DomainException with the reasons of the modules that still need the course
     */
    public void deleteIfUnused(Long id) throws DomainException {
        List<ErrorMessage> reasons =
                deletionChecks.stream()
                        .map(check -> check.reasonToKeep(id))
                        .flatMap(Optional::stream)
                        .map(reason -> new ErrorMessage(reason, AlertLevel.ERROR))
                        .toList();
        if (!reasons.isEmpty()) {
            throw new DomainException(reasons);
        }
        deleteById(id);
    }
}
