package com.sqidram.example.grading.domain.valueobject;

import org.jmolecules.ddd.annotation.ValueObject;

/** How much a course counts in the report card: its number of credits. */
@ValueObject
public record CourseWeight(CourseId course, int credits) {}
