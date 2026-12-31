// Copyright (c) 2025-2026 sqidram. Licensed under the Apache License, Version 2.0 (see LICENSE).
package com.sqidram.example.student.internal.web.controller;

import com.sqidram.barkousframework.kernel.cqrs.CommandBus;
import com.sqidram.barkousframework.kernel.cqrs.QueryBus;
import com.sqidram.barkousframework.kernel.error.DomainException;
import com.sqidram.barkousframework.kernel.paging.PageQuery;
import com.sqidram.barkousframework.kernel.paging.PagedResult;
import com.sqidram.barkousframework.kernel.search.QueryableAttribute;
import com.sqidram.example.student.domain.aggregate.StudentId;
import com.sqidram.example.student.internal.application.command.EnrollStudentCommand;
import com.sqidram.example.student.internal.application.command.RenameStudentCommand;
import com.sqidram.example.student.internal.application.query.GetStudentQuery;
import com.sqidram.example.student.internal.application.query.GetStudentSearchFieldsQuery;
import com.sqidram.example.student.internal.application.query.SearchStudentsQuery;
import com.sqidram.example.student.internal.application.request.EnrollStudentRequest;
import com.sqidram.example.student.internal.application.request.RenameStudentRequest;
import com.sqidram.example.student.internal.application.response.EnrolledStudent;
import com.sqidram.example.student.internal.application.response.StudentView;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import java.util.UUID;
import org.jmolecules.architecture.hexagonal.PrimaryAdapter;
import org.jspecify.annotations.Nullable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * Students REST API. Writing needs the {@code STUDENT_ADMIN} role; reading needs a valid token.
 *
 * <p>The controller only turns HTTP into commands and queries: the rules live in the domain.
 */
@PrimaryAdapter
@RestController
@RequestMapping("/api/v1/students")
public class StudentController {

    private final CommandBus commands;
    private final QueryBus queries;

    public StudentController(CommandBus commands, QueryBus queries) {
        this.commands = commands;
        this.queries = queries;
    }

    @PostMapping
    @PreAuthorize("hasRole('STUDENT_ADMIN')")
    public ResponseEntity<EnrolledStudent> enroll(@Valid @RequestBody EnrollStudentRequest request)
            throws DomainException {
        StudentId id = commands.dispatch(new EnrollStudentCommand(request.name(), request.email()));
        return ResponseEntity.created(URI.create("/api/v1/students/" + id))
                .body(new EnrolledStudent(id.value()));
    }

    @PutMapping("/{id}/name")
    @PreAuthorize("hasRole('STUDENT_ADMIN')")
    public ResponseEntity<Void> rename(
            @PathVariable UUID id, @Valid @RequestBody RenameStudentRequest request)
            throws DomainException {
        commands.dispatch(new RenameStudentCommand(new StudentId(id), request.name()));
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}")
    public StudentView get(@PathVariable UUID id) throws DomainException {
        return queries.ask(new GetStudentQuery(new StudentId(id)));
    }

    /**
     * {@code ?q=name:startWith:Al&page=0&size=20&sort=name,desc}; all students without {@code q}.
     */
    @GetMapping
    public PagedResult<StudentView> search(
            @RequestParam(name = "q", required = false) @Nullable String filter,
            PageQuery pageQuery)
            throws DomainException {
        return queries.ask(new SearchStudentsQuery(filter, pageQuery));
    }

    @GetMapping("/search-fields")
    public List<QueryableAttribute> searchFields() throws DomainException {
        return queries.ask(new GetStudentSearchFieldsQuery());
    }
}
