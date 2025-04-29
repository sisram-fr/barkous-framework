package fr.sisram.barkousframework.core.spi.mapper;

import fr.sisram.barkousframework.exceptions.contract.DomainException;
import org.mapstruct.*;

public interface AbstractMapper<M, D> {

    // =========================== Data & Model Mapping Methods

    M dataToModelMapper(D data) throws DomainException;

    @InheritInverseConfiguration(name = "dataToModelMapper")
    D modelToDataMapper(M model) throws DomainException;

    @IterableMapping(nullValueMappingStrategy = NullValueMappingStrategy.RETURN_NULL)
    Iterable<M> datasToModelsMapper(Iterable<D> datas) throws DomainException;

    @IterableMapping(nullValueMappingStrategy = NullValueMappingStrategy.RETURN_NULL)
    Iterable<D> modelsToDatasMapper(Iterable<M> models) throws DomainException;

    // =========================== Update Full & Partial Methods

    @InheritConfiguration(name = "dataToModelMapper")
    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    void partialUpdateFromData(D data, @MappingTarget M model) throws DomainException;
}
