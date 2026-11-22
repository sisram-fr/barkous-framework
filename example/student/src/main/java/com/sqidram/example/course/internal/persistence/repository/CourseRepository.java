package com.sqidram.example.course.internal.persistence.repository;

import com.sqidram.barkousframework.data.BarkousRepository;
import com.sqidram.example.course.internal.persistence.entity.CourseEntity;

public interface CourseRepository extends BarkousRepository<CourseEntity, Long> {}
