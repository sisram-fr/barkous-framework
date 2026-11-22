package com.sqidram.example.grading.internal.persistence.repository;

import com.sqidram.barkousframework.data.BarkousRepository;
import com.sqidram.example.grading.internal.persistence.entity.RosterStudentEntity;
import java.util.UUID;

/** Spring Data repository of the grading_student table. */
public interface RosterStudentJpaRepository extends BarkousRepository<RosterStudentEntity, UUID> {}
