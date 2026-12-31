// Copyright (c) 2025-2026 sqidram. Licensed under the Apache License, Version 2.0 (see LICENSE).
package com.sqidram.example.grading.internal.persistence.repository;

import com.sqidram.barkousframework.data.BarkousRepository;
import com.sqidram.example.grading.internal.persistence.entity.RosterStudentEntity;
import java.util.UUID;

/** Spring Data repository of the grading_student table. */
public interface RosterStudentJpaRepository extends BarkousRepository<RosterStudentEntity, UUID> {}
