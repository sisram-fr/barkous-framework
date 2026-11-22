package com.sqidram.example.student.internal.application.response;

import java.util.UUID;

/** Answer of an enrollment: the identifier of the new student. */
public record EnrolledStudent(UUID id) {}
