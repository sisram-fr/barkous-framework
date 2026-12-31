// Copyright (c) 2025-2026 sqidram. Licensed under the Apache License, Version 2.0 (see LICENSE).
package com.sqidram.example.grading.domain.aggregate;

import com.sqidram.barkousframework.kernel.ddd.BaseAggregateRoot;
import com.sqidram.barkousframework.kernel.error.AlertLevel;
import com.sqidram.barkousframework.kernel.error.DomainException;
import com.sqidram.example.grading.domain.event.GradeRecordedEvent;
import com.sqidram.example.grading.domain.valueobject.CourseId;
import com.sqidram.example.grading.domain.valueobject.Grade;
import com.sqidram.example.grading.domain.valueobject.RecordedGrade;
import com.sqidram.example.grading.domain.valueobject.Term;
import com.sqidram.example.student.domain.aggregate.StudentId;
import java.time.Clock;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Aggregate root: the grades of one student for one term. It keeps the other aggregates by
 * identifier only ({@link StudentId}, {@link CourseId}).
 *
 * <p>Rule: at most {@value #MAX_GRADES_PER_COURSE} grades per course and per term.
 */
public class GradeSheet extends BaseAggregateRoot<GradeSheet, GradeSheetId> {

    static final int MAX_GRADES_PER_COURSE = 10;

    private final GradeSheetId id;
    private final StudentId student;
    private final Term term;
    private final List<RecordedGrade> grades;

    private GradeSheet(GradeSheetId id, StudentId student, Term term, List<RecordedGrade> grades) {
        this.id = id;
        this.student = student;
        this.term = term;
        this.grades = new ArrayList<>(grades);
    }

    /** Opens the empty grade sheet of a student for a term. */
    public static GradeSheet open(StudentId student, Term term) {
        return new GradeSheet(GradeSheetId.generate(), student, term, List.of());
    }

    /** Rebuilds a stored sheet. Used by the persistence adapter only: no rule, no event. */
    public static GradeSheet restore(
            GradeSheetId id, StudentId student, Term term, List<RecordedGrade> grades) {
        return new GradeSheet(id, student, term, grades);
    }

    /**
     * Records a grade in a course.
     *
     * @throws DomainException when the course already has the maximum number of grades
     */
    public void record(CourseId course, Grade grade, Clock clock) throws DomainException {
        long count = grades.stream().filter(recorded -> recorded.course().equals(course)).count();
        if (count >= MAX_GRADES_PER_COURSE) {
            throw new DomainException(
                    "A course has at most " + MAX_GRADES_PER_COURSE + " grades per term",
                    AlertLevel.ERROR);
        }
        grades.add(new RecordedGrade(course, grade));
        registerEvent(
                new GradeRecordedEvent(
                        student, term.toString(), course, grade.value(), clock.instant()));
    }

    /** The grades of each course, in the order they were recorded. */
    public Map<CourseId, List<Grade>> gradesByCourse() {
        Map<CourseId, List<Grade>> byCourse = new LinkedHashMap<>();
        for (RecordedGrade recorded : grades) {
            byCourse.computeIfAbsent(recorded.course(), key -> new ArrayList<>())
                    .add(recorded.grade());
        }
        return byCourse;
    }

    @Override
    public GradeSheetId getId() {
        return id;
    }

    public StudentId getStudent() {
        return student;
    }

    public Term getTerm() {
        return term;
    }

    public List<RecordedGrade> getGrades() {
        return List.copyOf(grades);
    }
}
