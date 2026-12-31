// Copyright (c) 2025-2026 sqidram. Licensed under the Apache License, Version 2.0 (see LICENSE).
package com.sqidram.example.student.domain.repository;

import com.sqidram.example.student.domain.aggregate.Student;
import com.sqidram.example.student.domain.aggregate.StudentId;
import com.sqidram.example.student.domain.valueobject.Email;
import java.util.Optional;
import org.jmolecules.ddd.annotation.Repository;

/** All the students. The domain defines this port; the persistence adapter implements it. */
@Repository
public interface StudentRepository {

    void save(Student student);

    Optional<Student> findById(StudentId id);

    boolean existsByEmail(Email email);
}
