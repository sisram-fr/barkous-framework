package com.sqidram.example.student.internal.application.command;

import com.sqidram.barkousframework.kernel.cqrs.Command;
import com.sqidram.example.student.domain.aggregate.StudentId;

/** Enroll a new student. Returns the identifier of the student. */
public record EnrollStudentCommand(String name, String email) implements Command<StudentId> {}
