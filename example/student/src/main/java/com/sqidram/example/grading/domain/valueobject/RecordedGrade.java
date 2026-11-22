package com.sqidram.example.grading.domain.valueobject;

import org.jmolecules.ddd.annotation.ValueObject;

/** A grade obtained in a course. */
@ValueObject
public record RecordedGrade(CourseId course, Grade grade) {}
