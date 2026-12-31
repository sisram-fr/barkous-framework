// Copyright (c) 2025-2026 sqidram. Licensed under the Apache License, Version 2.0 (see LICENSE).
package com.sqidram.example.grading.internal.persistence.adapter;

import com.sqidram.example.grading.internal.application.port.StudentRoster;
import com.sqidram.example.grading.internal.persistence.entity.RosterStudentEntity;
import com.sqidram.example.grading.internal.persistence.repository.RosterStudentJpaRepository;
import com.sqidram.example.student.domain.aggregate.StudentId;
import java.util.Optional;
import org.jmolecules.architecture.hexagonal.SecondaryAdapter;
import org.springframework.stereotype.Component;

/** Stores the {@link StudentRoster} in the grading_student table. */
@SecondaryAdapter
@Component
class StudentRosterAdapter implements StudentRoster {

    private final RosterStudentJpaRepository repository;

    StudentRosterAdapter(RosterStudentJpaRepository repository) {
        this.repository = repository;
    }

    @Override
    public void put(StudentId id, String name) {
        repository.save(new RosterStudentEntity(id.value(), name));
    }

    @Override
    public Optional<String> nameOf(StudentId id) {
        return repository.findById(id.value()).map(RosterStudentEntity::getName);
    }
}
