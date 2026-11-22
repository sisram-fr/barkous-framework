package com.sqidram.example.student.internal.application.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Body of a rename. */
public record RenameStudentRequest(@NotBlank @Size(max = 100) String name) {}
