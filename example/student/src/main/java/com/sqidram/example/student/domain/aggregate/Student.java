// Copyright (c) 2025-2026 sqidram. Licensed under the Apache License, Version 2.0 (see LICENSE).
package com.sqidram.example.student.domain.aggregate;

import com.sqidram.barkousframework.kernel.ddd.BaseAggregateRoot;
import com.sqidram.barkousframework.kernel.error.AlertLevel;
import com.sqidram.barkousframework.kernel.error.DomainException;
import com.sqidram.example.student.domain.event.StudentEnrolledEvent;
import com.sqidram.example.student.domain.event.StudentRenamedEvent;
import com.sqidram.example.student.domain.valueobject.Email;
import java.time.Clock;
import java.time.LocalDate;

/**
 * A student of the school, the aggregate root of this context.
 *
 * <p>A student is created by {@link #enroll}, which checks the rules and records a {@link
 * StudentEnrolledEvent}. The state only changes through methods named after the business, never
 * through setters.
 */
public class Student extends BaseAggregateRoot<Student, StudentId> {

    static final int MAX_NAME_LENGTH = 100;

    private final StudentId id;
    private String name;
    private final Email email;
    private final LocalDate enrolledOn;

    private Student(StudentId id, String name, Email email, LocalDate enrolledOn) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.enrolledOn = enrolledOn;
    }

    /**
     * Enrolls a new student today.
     *
     * @param enrolledBy the user name of the person who enrolls the student: the domain gets it as
     *     a plain value and does not know how users are authenticated
     * @throws DomainException when the name is empty or too long
     */
    public static Student enroll(String name, Email email, String enrolledBy, Clock clock)
            throws DomainException {
        Student student =
                new Student(StudentId.generate(), checkName(name), email, LocalDate.now(clock));
        student.registerEvent(
                new StudentEnrolledEvent(
                        student.id, student.name, email.value(), enrolledBy, clock.instant()));
        return student;
    }

    /** Rebuilds a stored student. Used by the persistence adapter only: no rule, no event. */
    public static Student restore(StudentId id, String name, Email email, LocalDate enrolledOn) {
        return new Student(id, name, email, enrolledOn);
    }

    /**
     * Gives the student a new name and records a {@link StudentRenamedEvent}.
     *
     * @throws DomainException when the new name is empty or too long
     */
    public void rename(String newName, Clock clock) throws DomainException {
        this.name = checkName(newName);
        registerEvent(new StudentRenamedEvent(id, name, clock.instant()));
    }

    @Override
    public StudentId getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public Email getEmail() {
        return email;
    }

    public LocalDate getEnrolledOn() {
        return enrolledOn;
    }

    private static String checkName(String name) throws DomainException {
        String trimmed = name.trim();
        if (trimmed.isEmpty() || trimmed.length() > MAX_NAME_LENGTH) {
            throw new DomainException(
                    "The name must have between 1 and " + MAX_NAME_LENGTH + " characters",
                    AlertLevel.ERROR);
        }
        return trimmed;
    }
}
