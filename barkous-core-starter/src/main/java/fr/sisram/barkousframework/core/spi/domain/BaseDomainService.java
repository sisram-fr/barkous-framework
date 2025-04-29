package fr.sisram.barkousframework.core.spi.domain;

import com.querydsl.core.types.Predicate;
import fr.sisram.barkousframework.core.spi.model.domain.DomainModel;
import fr.sisram.barkousframework.core.spi.model.meta.DataAttribute;
import fr.sisram.barkousframework.core.spi.model.predicate.PredicateQueryParser;
import fr.sisram.barkousframework.core.spi.repository.BarkousRepository;
import fr.sisram.barkousframework.core.spi.repository.EntityManagerContext;
import fr.sisram.barkousframework.exceptions.contract.DomainException;
import fr.sisram.barkousframework.exceptions.contract.errorpayload.AlertLevel;
import java.io.Serializable;
import java.lang.reflect.ParameterizedType;
import java.text.MessageFormat;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Example;
import org.springframework.data.domain.Pageable;

@Slf4j
@RequiredArgsConstructor
public abstract class BaseDomainService<
                R extends BarkousRepository<M, ID>,
                M extends DomainModel<ID>,
                ID extends Serializable>
        implements DomainService<M, ID> {

    protected final R repository;

    protected final EntityManagerContext entityManagerContext;

    @Override
    public M create(M model) throws DomainException {
        log.debug("Create for {}", model.getClass());
        return this.repository.save(model);
    }

    @Override
    public M createAndFlush(M model) {
        log.debug("Create and flush for {}", model.getClass());
        return this.repository.saveAndFlush(model);
    }

    @Override
    public Iterable<M> findAll(Pageable pageable) {
        log.debug("Find all with pageable {}", pageable);
        return this.repository.findAll(pageable);
    }

    @Override
    public Iterable<M> create(Iterable<M> models) throws DomainException {
        log.debug("Create for {}", models.getClass());
        return this.repository.saveAll(models);
    }

    @Override
    public Iterable<M> createAndFlush(Iterable<M> models) {
        log.debug("Create and flush for {}", models.getClass());
        return this.repository.saveAllAndFlush(models);
    }

    @Override
    public Iterable<String> findDistinctValues(
            Pageable pageable, String attributeName, String attributeValue) throws DomainException {
        log.debug("Get all distinct values for attribute name {}", attributeName);
        return this.entityManagerContext.findDistinctValues(
                attributeName, attributeValue, pageable, getEntityType());
    }

    @Override
    public Iterable<DataAttribute> getQueryableAttributes() throws DomainException {
        log.debug("Get all queryable attribute");
        return this.entityManagerContext.getQueryableAttributes(getEntityType());
    }

    @Override
    public Iterable<M> getAllByPredicate(String searchQuery) {
        log.debug("Get all by predicate for {} on variable {}", searchQuery);
        Predicate predicateBooleanExpression = predicateFromQuery(searchQuery);
        return this.repository.findAll(predicateBooleanExpression);
    }

    @Override
    public Iterable<M> getAllByPredicate(String searchQuery, Pageable pageable) {
        log.debug("Get all by predicate for {} with pageable {}", searchQuery, pageable);
        Predicate predicateBooleanExpression = predicateFromQuery(searchQuery);
        return this.repository.findAll(predicateBooleanExpression, pageable);
    }

    private Predicate predicateFromQuery(String searchQuery) {
        String entityName = this.entityManagerContext.getEntityName(this.getEntityType());
        log.debug("Create predicate from query {} on variable {}", searchQuery, entityName);
        return PredicateQueryParser.parse(searchQuery, entityName, getEntityType()).build();
    }

    @Override
    public boolean existById(ID id) {
        log.debug("Check if the model with ID {} exists", id);
        return this.repository.existsById(id);
    }

    @Override
    public boolean exist(M model) throws DomainException {
        log.debug("Check if this model exists {} : ", model.getClass());
        return this.repository.existsById(model.getId());
    }

    @Override
    public M getById(ID id) throws DomainException {
        log.debug("Get the model with ID {}", id);
        return this.repository
                .findById(id)
                .orElseThrow(
                        () ->
                                new DomainException(
                                        MessageFormat.format("Object with ID {0} not found !", id),
                                        AlertLevel.ERROR));
    }

    @Override
    public M get(M model) throws DomainException {
        log.debug("Get this model {}", model.getClass());
        return this.getById(model.getId());
    }

    @Override
    public Iterable<M> getByExample(M model, Pageable pageable) throws DomainException {
        log.debug("Get by example for {} with pageable {}", model.getClass(), pageable);
        return this.repository.findAll(Example.of(model), pageable);
    }

    @Override
    public Iterable<M> getByExample(M model) throws DomainException {
        log.debug("Get by example for {}", model.getClass());
        return this.repository.findAll(Example.of(model));
    }

    @Override
    public Iterable<M> getAllByIds(Iterable<ID> ids) {
        log.debug("Get all by IDs in {}", ids.getClass());
        return this.repository.findAllById(ids);
    }

    @Override
    public M update(M model) throws DomainException {
        log.debug("Update for {}", model.getClass());
        M existingModel = this.get(model);
        if (existingModel != null) {
            return this.repository.save(model);
        }
        throw new DomainException(
                MessageFormat.format(
                        "Object element with ID : {0} was not updated, cause element not found",
                        model.getId()),
                AlertLevel.ERROR);
    }

    @Override
    public M partialUpdate(M model) throws DomainException {
        log.debug("Partial Update for {}", model.getClass());
        M existingModel = this.get(model);
        if (existingModel != null) {
            return this.repository.save(model);
        }
        throw new DomainException(
                MessageFormat.format(
                        "Object element with ID : {0} was not updated, cause element not found",
                        model.getId()),
                AlertLevel.ERROR);
    }

    @Override
    public void delete(ID id) throws DomainException {
        log.debug("Delete the model with ID {}", id);
        this.repository.deleteById(id);
    }

    @Override
    public void delete(M model) throws DomainException {
        log.debug("Delete for {}", model.getClass());
        this.repository.deleteById(model.getId());
    }

    @Override
    public void delete(Iterable<M> models) throws DomainException {
        log.debug("Delete for {}", models.getClass());
        this.repository.deleteAll(models);
    }

    @Override
    public void deleteByIds(Iterable<ID> ids) {
        log.debug("Delete by IDs for {}", ids.getClass());
        ids.forEach(this.repository::deleteById);
    }

    @Override
    public void deleteAllInBatch() {
        log.debug("Delete All In Batch for {}", getEntityType());
        this.repository.deleteAllInBatch();
    }

    @Override
    public long count() {
        log.debug("Count the models");
        return this.repository.count();
    }

    private Class getEntityType() {
        return ((Class)
                ((ParameterizedType) getClass().getGenericSuperclass())
                        .getActualTypeArguments()[1]);
    }
}
