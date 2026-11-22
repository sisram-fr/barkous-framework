package com.sqidram.barkousframework.data;

import com.sqidram.barkousframework.kernel.crud.CrudService;
import com.sqidram.barkousframework.kernel.entity.PersistentEntity;
import com.sqidram.barkousframework.kernel.error.DomainException;
import com.sqidram.barkousframework.kernel.error.NotFoundException;
import com.sqidram.barkousframework.kernel.paging.PageQuery;
import com.sqidram.barkousframework.kernel.paging.PagedResult;
import com.sqidram.barkousframework.kernel.search.QueryableAttribute;
import java.io.Serializable;
import java.lang.reflect.ParameterizedType;
import java.util.Collection;
import java.util.List;
import org.jmolecules.architecture.hexagonal.SecondaryAdapter;
import org.jspecify.annotations.Nullable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Example;

/**
 * Ready-made {@link CrudService} on Spring Data JPA. Extend it once per entity of a supporting
 * context:
 *
 * <pre>{@code
 * @Service
 * class CourseService extends JpaCrudService<CourseRepository, Course, Long> {
 *     CourseService(CourseRepository repository, EntitySearchSupport support) {
 *         super(repository, support);
 *     }
 * }
 * }</pre>
 *
 * <p>Search, sorting and autocomplete use {@link EntitySearch}. For a core domain, write command
 * handlers and a read model instead.
 *
 * @param <R> repository type
 * @param <M> entity type
 * @param <ID> identifier type
 */
@SecondaryAdapter
public abstract class JpaCrudService<
                R extends BarkousRepository<M, ID>,
                M extends PersistentEntity<ID>,
                ID extends Serializable>
        implements CrudService<M, ID> {

    protected final R repository;
    protected final EntitySearchSupport entitySearchSupport;
    private final Class<M> entityType;
    private final EntitySearch<M> search;

    private BarkousSearchProperties searchProperties = new BarkousSearchProperties();

    protected JpaCrudService(R repository, EntitySearchSupport entitySearchSupport) {
        this.repository = repository;
        this.entitySearchSupport = entitySearchSupport;
        this.entityType = resolveEntityType();
        this.search =
                new EntitySearch<>(
                        repository, entityType, entitySearchSupport, () -> searchProperties);
    }

    /** The search limits, set by the data feature. */
    @Autowired(required = false)
    public void setSearchProperties(BarkousSearchProperties searchProperties) {
        this.searchProperties = searchProperties;
    }

    protected Class<M> getEntityType() {
        return entityType;
    }

    @Override
    public M create(M entity) throws DomainException {
        return repository.save(entity);
    }

    @Override
    public List<M> createAll(Collection<M> entities) throws DomainException {
        return repository.saveAll(entities);
    }

    @Override
    public M getById(ID id) throws DomainException {
        return repository.findById(id).orElseThrow(() -> NotFoundException.of(resourceName(), id));
    }

    @Override
    public List<M> getAllByIds(Collection<ID> ids) {
        return repository.findAllById(ids);
    }

    @Override
    public PagedResult<M> findAll(PageQuery pageQuery) {
        return search.findAll(pageQuery);
    }

    @Override
    public PagedResult<M> findByExample(M probe, PageQuery pageQuery) {
        PageQuery query = pageQuery.withMaxSize(searchProperties.getMaxPageSize());
        return SpringDataPaging.toPagedResult(
                repository.findAll(
                        Example.of(probe), SpringDataPaging.toPageable(query, entityType)),
                query);
    }

    @Override
    public List<M> findByExample(M probe) {
        return repository.findAll(Example.of(probe));
    }

    @Override
    public PagedResult<M> search(String query, PageQuery pageQuery) {
        return search.search(query, pageQuery);
    }

    @Override
    public List<M> search(String query) {
        return search.search(query);
    }

    @Override
    public PagedResult<String> findDistinctValues(
            String attribute, @Nullable String prefix, PageQuery pageQuery) {
        return search.distinctValues(attribute, prefix, pageQuery);
    }

    @Override
    public List<QueryableAttribute> getQueryableAttributes() {
        return search.queryableAttributes();
    }

    @Override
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
    public boolean existsById(ID id) {
        return repository.existsById(id);
    }

    @Override
    public M update(M entity) throws DomainException {
        ID id = entity.getId();
        if (id == null || !repository.existsById(id)) {
            throw NotFoundException.of(resourceName(), id);
        }
        return repository.save(entity);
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
