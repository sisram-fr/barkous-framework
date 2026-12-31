// Copyright (c) 2025-2026 sqidram. Licensed under the Apache License, Version 2.0 (see LICENSE).
package com.sqidram.barkousframework.web;

import com.sqidram.barkousframework.kernel.crud.CrudService;
import com.sqidram.barkousframework.kernel.entity.PersistentEntity;
import com.sqidram.barkousframework.kernel.error.AlertLevel;
import com.sqidram.barkousframework.kernel.error.DomainException;
import com.sqidram.barkousframework.kernel.paging.PageQuery;
import com.sqidram.barkousframework.kernel.paging.PagedResult;
import com.sqidram.barkousframework.kernel.search.QueryableAttribute;
import com.sqidram.barkousframework.mapping.ResourceMapper;
import com.sqidram.barkousframework.mapping.RestResource;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Validator;
import java.io.Serializable;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import lombok.extern.slf4j.Slf4j;
import org.jmolecules.architecture.hexagonal.PrimaryAdapter;
import org.jspecify.annotations.Nullable;
import org.springframework.http.ResponseEntity;

/**
 * Base class for a REST controller on a {@link CrudService}, for supporting contexts.
 *
 * <p>Every operation is protected. The subclass chooses which ones it exposes, with its own
 * mappings and security:
 *
 * <pre>{@code
 * @GetMapping
 * PagedResult<CourseResource> list(PageQuery pageQuery) {
 *     return findAll(pageQuery);
 * }
 * }</pre>
 *
 * <p>For a core domain, send commands and queries through the buses instead.
 *
 * @param <M> entity type
 * @param <ID> identifier type
 * @param <R> resource type, the JSON exchanged with clients
 */
@Slf4j
@PrimaryAdapter
public abstract class CrudRestController<
        M extends PersistentEntity<ID>, ID extends Serializable, R extends RestResource<ID>> {

    protected final CrudService<M, ID> service;
    protected final ResourceMapper<M, R> mapper;
    protected final Validator validator;

    protected CrudRestController(
            CrudService<M, ID> service, ResourceMapper<M, R> mapper, Validator validator) {
        this.service = service;
        this.mapper = mapper;
        this.validator = validator;
    }

    protected R create(R resource) throws DomainException {
        log.debug("Create {}", resource.getClass().getSimpleName());
        validate(resource);
        return mapper.toResource(service.create(mapper.toModel(resource)));
    }

    protected List<R> createAll(List<R> resources) throws DomainException {
        log.debug("Create {} resources", resources.size());
        resources.forEach(this::validate);
        return mapper.toResources(service.createAll(mapper.toModels(resources)));
    }

    protected R getById(ID id) throws DomainException {
        return mapper.toResource(service.getById(id));
    }

    protected List<R> getByIds(List<ID> ids) {
        return mapper.toResources(service.getAllByIds(ids));
    }

    protected PagedResult<R> findAll(PageQuery pageQuery) {
        return service.findAll(pageQuery).map(mapper::toResource);
    }

    protected PagedResult<R> findByExample(R probe, PageQuery pageQuery) {
        return service.findByExample(mapper.toModel(probe), pageQuery).map(mapper::toResource);
    }

    protected PagedResult<R> search(String query, PageQuery pageQuery) {
        return service.search(query, pageQuery).map(mapper::toResource);
    }

    protected List<R> search(String query) {
        return mapper.toResources(service.search(query));
    }

    protected PagedResult<String> getDistinctValues(
            String attributeName, @Nullable String prefix, PageQuery pageQuery) {
        return service.findDistinctValues(attributeName, prefix, pageQuery);
    }

    protected List<QueryableAttribute> getQueryableAttributes() {
        return service.getQueryableAttributes();
    }

    /** Replaces the entity {@code id} with {@code resource}. */
    protected R update(ID id, R resource) throws DomainException {
        checkSameId(id, resource);
        validate(resource);
        resource.setId(id);
        return mapper.toResource(service.update(mapper.toModel(resource)));
    }

    /** Copies the non-null properties of {@code resource} into the entity {@code id}. */
    protected R partialUpdate(ID id, R resource) throws DomainException {
        checkSameId(id, resource);
        M existing = service.getById(id);
        mapper.updateModel(resource, existing);
        existing.setId(id);
        return mapper.toResource(service.update(existing));
    }

    protected ResponseEntity<Void> delete(ID id) {
        service.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    protected ResponseEntity<Void> deleteAll(List<ID> ids) {
        service.deleteAllById(ids);
        return ResponseEntity.noContent().build();
    }

    protected void validate(R resource) {
        Set<ConstraintViolation<R>> violations = validator.validate(resource);
        if (!violations.isEmpty()) {
            throw new ConstraintViolationException(violations);
        }
    }

    private void checkSameId(ID id, R resource) throws DomainException {
        if (resource.getId() != null && !Objects.equals(resource.getId(), id)) {
            throw new DomainException(
                    "The identifier of the body does not match the one of the URL",
                    AlertLevel.ERROR);
        }
    }
}
