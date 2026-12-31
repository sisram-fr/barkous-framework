// Copyright (c) 2025-2026 sqidram. Licensed under the Apache License, Version 2.0 (see LICENSE).
package com.sqidram.example.grading.internal.web.controller;

import com.sqidram.barkousframework.kernel.cqrs.CommandBus;
import com.sqidram.barkousframework.kernel.cqrs.QueryBus;
import com.sqidram.barkousframework.kernel.error.DomainException;
import com.sqidram.example.grading.internal.application.command.RecordGradeCommand;
import com.sqidram.example.grading.internal.application.query.GetReportCardQuery;
import com.sqidram.example.grading.internal.application.request.RecordGradeRequest;
import com.sqidram.example.grading.internal.application.response.ReportCardView;
import jakarta.validation.Valid;
import java.util.UUID;
import org.jmolecules.architecture.hexagonal.PrimaryAdapter;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Grades and report cards of a student, for a term such as {@code 2026-T1}. Recording a grade needs
 * the {@code TEACHER} role; reading a report card needs a valid token.
 */
@PrimaryAdapter
@RestController
@RequestMapping("/api/v1/students/{studentId}/terms/{term}")
public class GradingController {

    private final CommandBus commands;
    private final QueryBus queries;

    public GradingController(CommandBus commands, QueryBus queries) {
        this.commands = commands;
        this.queries = queries;
    }

    @PostMapping("/grades")
    @PreAuthorize("hasRole('TEACHER')")
    public ResponseEntity<Void> record(
            @PathVariable UUID studentId,
            @PathVariable String term,
            @Valid @RequestBody RecordGradeRequest request)
            throws DomainException {
        commands.dispatch(
                new RecordGradeCommand(studentId, term, request.courseId(), request.grade()));
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/report-card")
    public ReportCardView reportCard(@PathVariable UUID studentId, @PathVariable String term)
            throws DomainException {
        return queries.ask(new GetReportCardQuery(studentId, term));
    }
}
