// Copyright (c) 2025-2026 sqidram. Licensed under the Apache License, Version 2.0 (see LICENSE).
package com.sqidram.example.course.internal.persistence.repository;

import com.sqidram.barkousframework.data.BarkousRepository;
import com.sqidram.example.course.internal.persistence.entity.CourseEntity;

public interface CourseRepository extends BarkousRepository<CourseEntity, Long> {}
