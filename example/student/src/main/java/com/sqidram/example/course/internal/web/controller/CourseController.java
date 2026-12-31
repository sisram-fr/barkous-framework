// Copyright (c) 2025-2026 sqidram. Licensed under the Apache License, Version 2.0 (see LICENSE).
package com.sqidram.example.course.internal.web.controller;

import com.sqidram.barkousframework.kernel.error.DomainException;
import com.sqidram.barkousframework.kernel.paging.PageQuery;
import com.sqidram.barkousframework.kernel.paging.PagedResult;
import com.sqidram.barkousframework.web.CrudEndpoints;
import com.sqidram.barkousframework.web.CrudRestController;
import com.sqidram.example.course.internal.application.service.CourseService;
import com.sqidram.example.course.internal.persistence.entity.CourseEntity;
import com.sqidram.example.course.internal.web.mapper.CourseResourceMapper;
import com.sqidram.example.course.internal.web.resource.CourseResource;
import jakarta.validation.Validator;
import org.jspecify.annotations.Nullable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/** Courses REST API, built on the ready-made CRUD. Writing needs the {@code STUDENT_ADMIN} role. */
@RestController
@RequestMapping("/api/v1/courses")
class CourseController extends CrudRestController<CourseEntity, Long, CourseResource> {

    private final CourseService courses;

    CourseController(CourseService service, CourseResourceMapper mapper, Validator validator) {
        super(service, mapper, validator);
        this.courses = service;
    }

    /** {@code ?q=credits:gte:5&sort=code}; all courses without {@code q}. */
    @GetMapping
    PagedResult<CourseResource> list(
            @RequestParam(name = "q", required = false) @Nullable String filter,
            PageQuery pageQuery) {
        return filter == null || filter.isBlank() ? findAll(pageQuery) : search(filter, pageQuery);
    }

    @GetMapping(CrudEndpoints.BY_ID)
    CourseResource get(@PathVariable Long id) throws DomainException {
        return getById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('STUDENT_ADMIN')")
    CourseResource add(@RequestBody CourseResource course) throws DomainException {
        return create(course);
    }

    @PutMapping(CrudEndpoints.BY_ID)
    @PreAuthorize("hasRole('STUDENT_ADMIN')")
    CourseResource replace(@PathVariable Long id, @RequestBody CourseResource course)
            throws DomainException {
        return update(id, course);
    }

    @DeleteMapping(CrudEndpoints.BY_ID)
    @PreAuthorize("hasRole('STUDENT_ADMIN')")
    /** Refused with a 400 while another module still needs the course. */
    ResponseEntity<Void> remove(@PathVariable Long id) throws DomainException {
        courses.deleteIfUnused(id);
        return ResponseEntity.noContent().build();
    }
}
