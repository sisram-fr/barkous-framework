// Copyright (c) 2025-2026 sqidram. Licensed under the Apache License, Version 2.0 (see LICENSE).
package com.sqidram.example.student.domain.service;

import com.sqidram.barkousframework.kernel.error.AlertLevel;
import com.sqidram.barkousframework.kernel.error.DomainException;
import com.sqidram.example.student.domain.aggregate.Student;
import com.sqidram.example.student.domain.repository.StudentRepository;
import com.sqidram.example.student.domain.valueobject.Email;
import java.time.Clock;
import org.jmolecules.ddd.annotation.Service;

/**
 * Domain service: enrolls a student. The rule "one email, one student" is about all the students,
 * not about one, so it cannot live in {@link Student}: it lives here, with the {@link
 * StudentRepository} port.
 *
 * <p>It is plain Java: Barkous declares it as a bean because of the jMolecules {@code @Service}.
 */
@Service
public class StudentEnrollmentService {

    private final StudentRepository students;
    private final Clock clock;

    public StudentEnrollmentService(StudentRepository students, Clock clock) {
        this.students = students;
        this.clock = clock;
    }

    /**
     * Enrolls a new student. The caller saves it and publishes its events.
     *
     * @throws DomainException when the email is already used, or the name is invalid
     */
    public Student enroll(String name, Email email, String enrolledBy) throws DomainException {
        if (students.existsByEmail(email)) {
            throw new DomainException(
                    "A student is already enrolled with this email", AlertLevel.ERROR);
        }
        return Student.enroll(name, email, enrolledBy, clock);
    }
}
