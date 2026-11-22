package com.sqidram.example.course.internal.application.service;

import com.sqidram.barkousframework.data.EntitySearchSupport;
import com.sqidram.barkousframework.data.JpaCrudService;
import com.sqidram.barkousframework.kernel.error.AlertLevel;
import com.sqidram.barkousframework.kernel.error.DomainException;
import com.sqidram.barkousframework.kernel.error.ErrorMessage;
import com.sqidram.example.course.CourseDeletionCheck;
import com.sqidram.example.course.internal.persistence.entity.CourseEntity;
import com.sqidram.example.course.internal.persistence.repository.CourseRepository;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Create, read, update and search courses, all inherited from {@link JpaCrudService}. A course is
 * only deleted when no other module still needs it.
 */
@Service
@Transactional
public class CourseService extends JpaCrudService<CourseRepository, CourseEntity, Long> {

    private final List<CourseDeletionCheck> deletionChecks;

    CourseService(
            CourseRepository repository,
            EntitySearchSupport searchSupport,
            List<CourseDeletionCheck> deletionChecks) {
        super(repository, searchSupport);
        this.deletionChecks = List.copyOf(deletionChecks);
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
