// Copyright (c) 2025-2026 sqidram. Licensed under the Apache License, Version 2.0 (see LICENSE).
package com.sqidram.barkousframework.kernel.crud;

import com.sqidram.barkousframework.kernel.entity.PersistentEntity;
import com.sqidram.barkousframework.kernel.error.DomainException;
import com.sqidram.barkousframework.kernel.paging.PageQuery;
import com.sqidram.barkousframework.kernel.paging.PagedResult;
import com.sqidram.barkousframework.kernel.search.QueryableAttribute;
import java.io.Serializable;
import java.util.Collection;
import java.util.List;
import org.jmolecules.architecture.hexagonal.PrimaryPort;
import org.jspecify.annotations.Nullable;

/**
 * Ready-made create, read, update, delete and search operations on one kind of entity.
 *
 * <p>This is an accelerator for supporting contexts: reference data with few or no business rules.
 * For a core domain, use aggregates, commands and queries instead (see the kernel ddd and cqrs
 * packages).
 *
 * <p>Search queries use the {@link com.sqidram.barkousframework.kernel.search.SearchQueryParser}
 * syntax and only accept {@link com.sqidram.barkousframework.kernel.search.Queryable} fields. The
 * Spring Boot starter implements it with {@code JpaCrudService}.
 *
 * @param <M> entity type
 * @param <ID> identifier type
 */
@PrimaryPort
public interface CrudService<M extends PersistentEntity<ID>, ID extends Serializable> {

    M create(M entity) throws DomainException;

    List<M> createAll(Collection<M> entities) throws DomainException;

    /**
     * @throws DomainException when no entity has this identifier
     */
    M getById(ID id) throws DomainException;

    List<M> getAllByIds(Collection<ID> ids);

    PagedResult<M> findAll(PageQuery pageQuery);

    /** Entities whose non-null properties equal those of {@code probe}. */
    PagedResult<M> findByExample(M probe, PageQuery pageQuery);

    List<M> findByExample(M probe);

    PagedResult<M> search(String query, PageQuery pageQuery);

    List<M> search(String query);

    /** Distinct values of a queryable attribute starting with {@code prefix} (autocomplete). */
    PagedResult<String> findDistinctValues(
            String attribute, @Nullable String prefix, PageQuery pageQuery);

    List<QueryableAttribute> getQueryableAttributes();

    long count();

    boolean existsById(ID id);

    /**
     * @throws DomainException when the entity does not exist
     */
    M update(M entity) throws DomainException;

    void deleteById(ID id);

    void delete(M entity);

    void deleteAllById(Collection<ID> ids);

    void deleteAll();
}
