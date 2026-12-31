// Copyright (c) 2025-2026 sqidram. Licensed under the Apache License, Version 2.0 (see LICENSE).
package com.sqidram.example.student.domain.aggregate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.sqidram.barkousframework.kernel.error.DomainException;
import com.sqidram.example.student.domain.event.StudentEnrolledEvent;
import com.sqidram.example.student.domain.valueobject.Email;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import org.junit.jupiter.api.Test;

/** The domain is plain Java: it is tested without Spring. */
class StudentTest {

    private static final Instant NOW = Instant.parse("2026-09-01T08:00:00Z");
    private static final Clock CLOCK = Clock.fixed(NOW, ZoneOffset.UTC);

    @Test
    void enrollingRecordsAStudentEnrolledEvent() throws DomainException {
        Student student =
                Student.enroll("  Ada Lovelace ", Email.of("Ada@Example.org"), "alice", CLOCK);

        assertThat(student.getName()).isEqualTo("Ada Lovelace");
        assertThat(student.getEmail().value()).isEqualTo("ada@example.org");
        assertThat(student.getEnrolledOn()).isEqualTo(LocalDate.of(2026, 9, 1));
        assertThat(student.pullDomainEvents())
                .containsExactly(
                        new StudentEnrolledEvent(
                                student.getId(), "Ada Lovelace", "ada@example.org", "alice", NOW));
    }

    @Test
    void aNameIsRequired() {
        assertThatThrownBy(() -> Student.enroll(" ", Email.of("ada@example.org"), "alice", CLOCK))
                .isInstanceOf(DomainException.class);
    }

    @Test
    void anEmailMustBeValid() throws DomainException {
        assertThatThrownBy(() -> Email.of("not-an-email")).isInstanceOf(DomainException.class);
        assertThat(Email.of("A@B.io")).isEqualTo(Email.of("a@b.io"));
    }

    @Test
    void renamingKeepsTheRules() throws DomainException {
        Student student = Student.enroll("Ada", Email.of("ada@example.org"), "alice", CLOCK);

        student.rename("Ada King", CLOCK);

        assertThat(student.getName()).isEqualTo("Ada King");
        assertThatThrownBy(() -> student.rename("x".repeat(101), CLOCK))
                .isInstanceOf(DomainException.class);
    }

    @Test
    void aRestoredStudentHasNoEvent() throws DomainException {
        Student student =
                Student.restore(
                        StudentId.generate(),
                        "Ada",
                        Email.of("ada@example.org"),
                        LocalDate.of(2026, 9, 1));

        assertThat(student.pullDomainEvents()).isEmpty();
    }
}
