// Copyright (c) 2025-2026 sqidram. Licensed under the Apache License, Version 2.0 (see LICENSE).
package com.sqidram.barkousframework.data;

import com.sqidram.barkousframework.kernel.crud.CrudService;
import com.sqidram.barkousframework.kernel.entity.PersistentEntity;
import com.sqidram.barkousframework.kernel.error.DomainException;
import com.sqidram.barkousframework.kernel.error.NotFoundException;
import com.sqidram.barkousframework.kernel.paging.PageQuery;
import com.sqidram.barkousframework.kernel.paging.PagedResult;
import com.sqidram.barkousframework.kernel.search.QueryableAttribute;
import com.sqidram.barkousframework.kernel.search.SearchSchema;
import com.sqidram.barkousframework.kernel.search.Searcher;
import java.io.Serializable;
import java.lang.reflect.ParameterizedType;
import java.util.Collection;
import java.util.List;
import java.util.Set;
import org.hibernate.Hibernate;
import org.jmolecules.architecture.hexagonal.SecondaryAdapter;
import org.jspecify.annotations.Nullable;
import org.springframework.beans.BeanWrapperImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Example;
import org.springframework.transaction.annotation.Transactional;

/**
 * Ready-made {@link CrudService} on Spring Data JPA. Extend it once per entity of a supporting
 * context:
 *
 * <pre>{@code
 * @Service
 * class CourseService extends JpaCrudService<CourseRepository, Course, Long> {
 *     CourseService(CourseRepository repository, JpaSearchFactory searches) {
 *         super(repository, searches);
 *     }
 * }
 * }</pre>
 *
 * <p>Search, sorting and autocomplete use a {@link Searcher} on the {@code @Queryable} fields of
 * the entity: here the entity is its own read model. For a core domain, write command handlers and
 * a read model instead.
 *
 * <p>Every method runs in a transaction (read-only for the reads): a subclass does not need
 * {@code @Transactional}. The entity leaves the service detached, because open-in-view is off. A
 * lazy relation that the REST resource reads must be loaded here: list it in {@link
 * #fetchedRelations()}.
 *
 * @param <R> repository type
 * @param <M> entity type
 * @param <ID> identifier type
 */
@SecondaryAdapter
@Transactional
public abstract class JpaCrudService<
                R extends BarkousRepository<M, ID>,
                M extends PersistentEntity<ID>,
                ID extends Serializable>
        implements CrudService<M, ID> {

    protected final R repository;
    protected final JpaSearchFactory searchFactory;
    private final Class<M> entityType;
    private final Searcher<M> search;

    private BarkousSearchProperties searchProperties = new BarkousSearchProperties();

    /**
     * @throws IllegalStateException when a {@code @Queryable} field of the entity is wrong
     */
    protected JpaCrudService(R repository, JpaSearchFactory searchFactory) {
        this.repository = repository;
        this.searchFactory = searchFactory;
        this.entityType = resolveEntityType();
        this.search =
                searchFactory.searcher(
                        SearchSchema.of(entityType),
                        repository,
                        entityType,
                        () -> searchProperties.toLimits());
    }

    /** The search limits, set by the data feature. */
    @Autowired(required = false)
    public void setSearchProperties(BarkousSearchProperties searchProperties) {
        this.searchProperties = searchProperties;
    }

    protected Class<M> getEntityType() {
        return entityType;
    }

    /**
     * The lazy relations to load before the entity leaves the service, by property name ({@code
     * "topics"}). The controller maps a detached entity: reading a relation that is not loaded
     * throws {@code LazyInitializationException}. Add {@code @BatchSize} on the relation so a page
     * of entities loads it in one query, not one query per row.
     */
    protected Set<String> fetchedRelations() {
        return Set.of();
    }

    /** Loads the {@link #fetchedRelations()} of the entity, inside the open transaction. */
    protected M fetch(M entity) {
        Set<String> relations = fetchedRelations();
        if (!relations.isEmpty()) {
            BeanWrapperImpl properties = new BeanWrapperImpl(entity);
            relations.forEach(
                    relation -> Hibernate.initialize(properties.getPropertyValue(relation)));
        }
        return entity;
    }

    private List<M> fetchAll(List<M> entities) {
        entities.forEach(this::fetch);
        return entities;
    }

    private PagedResult<M> fetchAll(PagedResult<M> page) {
        fetchAll(page.content());
        return page;
    }

    @Override
    public M create(M entity) throws DomainException {
        return fetch(repository.save(entity));
    }

    @Override
    public List<M> createAll(Collection<M> entities) throws DomainException {
        return fetchAll(repository.saveAll(entities));
    }

    @Override
    @Transactional(readOnly = true)
    public M getById(ID id) throws DomainException {
        return fetch(
                repository
                        .findById(id)
                        .orElseThrow(() -> NotFoundException.of(resourceName(), id)));
    }

    @Override
    @Transactional(readOnly = true)
    public List<M> getAllByIds(Collection<ID> ids) {
        return fetchAll(repository.findAllById(ids));
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResult<M> findAll(PageQuery pageQuery) {
        return fetchAll(search.search(null, pageQuery));
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResult<M> findByExample(M probe, PageQuery pageQuery) {
        PageQuery query = pageQuery.withMaxSize(searchProperties.getMaxPageSize());
        return fetchAll(
                SpringDataPaging.toPagedResult(
                        repository.findAll(
                                Example.of(probe),
                                SpringDataPaging.toPageable(
                                        query, search.schema().sort(query.sort()))),
                        query));
    }

    @Override
    @Transactional(readOnly = true)
    public List<M> findByExample(M probe) {
        return fetchAll(repository.findAll(Example.of(probe)));
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResult<M> search(String query, PageQuery pageQuery) {
        return fetchAll(search.search(query, pageQuery));
    }

    @Override
    @Transactional(readOnly = true)
    public List<M> search(String query) {
        return fetchAll(search.list(query));
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResult<String> findDistinctValues(
            String attribute, @Nullable String prefix, PageQuery pageQuery) {
        return search.distinctValues(attribute, prefix, pageQuery);
    }

    @Override
    public List<QueryableAttribute> getQueryableAttributes() {
        return search.attributes();
    }

    @Override
    @Transactional(readOnly = true)
    public long count() {
        return repository.count();
    }

    /**
     * The name of the resource in error messages: the entity class name without its {@code Entity}
     * suffix ({@code CourseEntity} gives {@code Course}). Override it to choose another name.
     */
    protected String resourceName() {
        String name = entityType.getSimpleName();
        return name.endsWith("Entity") && name.length() > "Entity".length()
                ? name.substring(0, name.length() - "Entity".length())
                : name;
    }

    @Override
    @Transactional(readOnly = true)
    public boolean existsById(ID id) {
        return repository.existsById(id);
    }

    @Override
    public M update(M entity) throws DomainException {
        ID id = entity.getId();
        if (id == null || !repository.existsById(id)) {
            throw NotFoundException.of(resourceName(), id);
        }
        return fetch(repository.save(entity));
    }

    @Override
    public void deleteById(ID id) {
        repository.deleteById(id);
    }

    @Override
    public void delete(M entity) {
        repository.delete(entity);
    }

    @Override
    public void deleteAllById(Collection<ID> ids) {
        repository.deleteAllById(ids);
    }

    @Override
    public void deleteAll() {
        repository.deleteAllInBatch();
    }

    @SuppressWarnings("unchecked")
    private Class<M> resolveEntityType() {
        Class<?> type = getClass();
        while (type.getSuperclass() != JpaCrudService.class) {
            type = type.getSuperclass();
        }
        return (Class<M>)
                ((ParameterizedType) type.getGenericSuperclass()).getActualTypeArguments()[1];
    }
}
