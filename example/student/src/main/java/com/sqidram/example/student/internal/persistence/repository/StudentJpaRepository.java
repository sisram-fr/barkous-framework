// Copyright (c) 2025-2026 sqidram. Licensed under the Apache License, Version 2.0 (see LICENSE).
package com.sqidram.example.student.internal.persistence.repository;

import com.sqidram.barkousframework.data.BarkousRepository;
import com.sqidram.example.student.internal.persistence.entity.StudentEntity;
import java.util.UUID;

/** Spring Data repository of the student table. */
public interface StudentJpaRepository extends BarkousRepository<StudentEntity, UUID> {

    boolean existsByEmail(String email);
}
