// Copyright (c) 2025-2026 sqidram. Licensed under the Apache License, Version 2.0 (see LICENSE).
package com.sqidram.example.student.domain.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.sqidram.barkousframework.kernel.error.DomainException;
import com.sqidram.example.student.domain.aggregate.Student;
import com.sqidram.example.student.domain.aggregate.StudentId;
import com.sqidram.example.student.domain.repository.StudentRepository;
import com.sqidram.example.student.domain.valueobject.Email;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.Test;

/** The domain service, with an in-memory {@link StudentRepository}: no Spring, no database. */
class StudentEnrollmentServiceTest {

    private static final Clock CLOCK =
            Clock.fixed(Instant.parse("2026-09-01T08:00:00Z"), ZoneOffset.UTC);

    private final InMemoryStudentRepository students = new InMemoryStudentRepository();
    private final StudentEnrollmentService enrollment =
            new StudentEnrollmentService(students, CLOCK);

    @Test
    void enrollsANewStudent() throws DomainException {
        Student student = enrollment.enroll("Ada", Email.of("ada@example.org"), "alice");

        assertThat(student.getName()).isEqualTo("Ada");
    }

    @Test
    void oneEmailIsUsedByOneStudentOnly() throws DomainException {
        students.save(enrollment.enroll("Ada", Email.of("ada@example.org"), "alice"));

        assertThatThrownBy(() -> enrollment.enroll("Other Ada", Email.of("ADA@example.org"), "bob"))
                .isInstanceOf(DomainException.class)
                .hasMessageContaining("already enrolled");
    }

    private static final class InMemoryStudentRepository implements StudentRepository {

        private final Map<StudentId, Student> byId = new HashMap<>();

        @Override
        public void save(Student student) {
            byId.put(student.getId(), student);
        }

        @Override
        public Optional<Student> findById(StudentId id) {
            return Optional.ofNullable(byId.get(id));
        }

        @Override
        public boolean existsByEmail(Email email) {
            return byId.values().stream().anyMatch(student -> student.getEmail().equals(email));
        }
    }
}
