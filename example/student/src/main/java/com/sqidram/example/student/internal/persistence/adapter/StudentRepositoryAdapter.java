// Copyright (c) 2025-2026 sqidram. Licensed under the Apache License, Version 2.0 (see LICENSE).
package com.sqidram.example.student.internal.persistence.adapter;

import com.sqidram.barkousframework.kernel.error.AlertLevel;
import com.sqidram.barkousframework.kernel.error.DomainException;
import com.sqidram.barkousframework.kernel.error.ErrorMessage;
import com.sqidram.barkousframework.kernel.error.InfrastructureException;
import com.sqidram.example.student.domain.aggregate.Student;
import com.sqidram.example.student.domain.aggregate.StudentId;
import com.sqidram.example.student.domain.repository.StudentRepository;
import com.sqidram.example.student.domain.valueobject.Email;
import com.sqidram.example.student.internal.persistence.entity.StudentEntity;
import com.sqidram.example.student.internal.persistence.repository.StudentJpaRepository;
import java.util.Optional;
import org.jmolecules.architecture.hexagonal.SecondaryAdapter;
import org.springframework.stereotype.Component;

/** Stores the {@link Student} aggregates in the student table. */
@SecondaryAdapter
@Component
class StudentRepositoryAdapter implements StudentRepository {

    private final StudentJpaRepository repository;

    StudentRepositoryAdapter(StudentJpaRepository repository) {
        this.repository = repository;
    }

    @Override
    public void save(Student student) {
        repository.save(
                new StudentEntity(
                        student.getId().value(),
                        student.getName(),
                        student.getEmail().value(),
                        student.getEnrolledOn()));
    }

    @Override
    public Optional<Student> findById(StudentId id) {
        return repository.findById(id.value()).map(StudentRepositoryAdapter::toStudent);
    }

    @Override
    public boolean existsByEmail(Email email) {
        return repository.existsByEmail(email.value());
    }

    private static Student toStudent(StudentEntity entity) {
        try {
            return Student.restore(
                    new StudentId(entity.getId()),
                    entity.getName(),
                    Email.of(entity.getEmail()),
                    entity.getEnrolledOn());
        } catch (DomainException exception) {
            throw new InfrastructureException(
                    new ErrorMessage(
                            "Stored student " + entity.getId() + " has an invalid email",
                            AlertLevel.ERROR));
        }
    }
}
