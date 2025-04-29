package fr.sisram.barkousframework.core.spi.domain;

import fr.sisram.barkousframework.core.spi.model.domain.DomainModel;
import fr.sisram.barkousframework.core.spi.model.meta.DataAttribute;
import fr.sisram.barkousframework.exceptions.contract.DomainException;
import java.io.Serializable;
import org.springframework.data.domain.Pageable;

public interface DomainService<M extends DomainModel<ID>, ID extends Serializable> {
    // =========================== Create Methods
    M create(M entity) throws DomainException;

    M createAndFlush(M entity) throws DomainException;

    Iterable<M> create(Iterable<M> entities) throws DomainException;

    Iterable<M> createAndFlush(Iterable<M> entities) throws DomainException;

    // =========================== Read Methods

    M getById(ID id) throws DomainException;

    M get(M entity) throws DomainException;

    Iterable<String> findDistinctValues(
            Pageable pageable, String attributeName, String attributeValue) throws DomainException;

    Iterable<DataAttribute> getQueryableAttributes() throws DomainException;

    Iterable<M> findAll(Pageable pageable) throws DomainException;

    Iterable<M> getAllByIds(Iterable<ID> ids) throws DomainException;

    Iterable<M> getByExample(M model, Pageable pageable) throws DomainException;

    Iterable<M> getByExample(M model) throws DomainException;

    Iterable<M> getAllByPredicate(String searchQuery) throws DomainException;

    // =========================== Update Methods

    Iterable<M> getAllByPredicate(String searchQuery, Pageable pageable) throws DomainException;

    M update(M entity) throws DomainException;

    M partialUpdate(M entity) throws DomainException;

    // =========================== Delete Methods

    void delete(M entity) throws DomainException;

    void delete(ID id) throws DomainException;

    void deleteByIds(Iterable<ID> ids) throws DomainException;

    void delete(Iterable<M> entities) throws DomainException;

    void deleteAllInBatch() throws DomainException;

    // =========================== Count Methods

    long count() throws DomainException;

    // ========================== =Exist Methods
    boolean existById(ID id) throws DomainException;

    boolean exist(M entity) throws DomainException;
}
