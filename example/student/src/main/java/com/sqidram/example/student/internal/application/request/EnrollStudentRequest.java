package com.sqidram.example.student.internal.application.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Body of an enrollment. */
public record EnrollStudentRequest(
        @NotBlank @Size(max = 100) String name, @NotBlank @Email String email) {}
