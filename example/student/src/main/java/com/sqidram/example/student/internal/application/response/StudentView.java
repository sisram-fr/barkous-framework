package com.sqidram.example.student.internal.application.response;

import java.time.LocalDate;
import java.util.UUID;
import org.jmolecules.architecture.cqrs.QueryModel;

/** A student as shown to readers. Read models are simple records, built for display. */
@QueryModel
public record StudentView(UUID id, String name, String email, LocalDate enrolledOn) {}
