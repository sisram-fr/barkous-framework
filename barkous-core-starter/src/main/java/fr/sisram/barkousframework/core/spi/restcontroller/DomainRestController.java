package fr.sisram.barkousframework.core.spi.restcontroller;

import fr.sisram.barkousframework.core.spi.domain.DomainService;
import fr.sisram.barkousframework.core.spi.mapper.AbstractMapper;
import fr.sisram.barkousframework.core.spi.model.data.RestDomainPayloadImpl;
import fr.sisram.barkousframework.core.spi.model.data.spi.DomainPayload;
import fr.sisram.barkousframework.core.spi.model.data.spi.DomainRestPayload;
import fr.sisram.barkousframework.core.spi.model.domain.DomainModel;
import fr.sisram.barkousframework.core.spi.model.domain.enums.SortDirectionEnum;
import fr.sisram.barkousframework.core.spi.model.meta.DataAttribute;
import fr.sisram.barkousframework.exceptions.contract.DomainException;
import fr.sisram.barkousframework.security.model.user.AuthenticatedUserDetails;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Validator;
import java.io.Serializable;
import java.util.Optional;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

@Slf4j
@RequiredArgsConstructor
public abstract class DomainRestController<
        S extends DomainService<M, ID>,
        D extends DomainPayload<ID>,
        ID extends Serializable,
        T extends AbstractMapper<M, D>,
        M extends DomainModel<ID>> {

    protected final S applicationService;

    protected final T abstractMapper;

    protected final Validator validator;

    // =========================== Create Methods

    protected D createResource(@RequestBody D dto) throws DomainException {
        log.info("Create resource for DTO {}", dto.getClass());
        this.validate(dto);
        M model = abstractMapper.dataToModelMapper(dto);
        return abstractMapper.modelToDataMapper(applicationService.create(model));
    }

    protected Iterable<D> createResource(@RequestBody Iterable<D> dtos) throws DomainException {
        log.info("Create resources for DTOs {}", dtos.getClass());
        dtos.forEach(this::validate);
        Iterable<M> models = abstractMapper.datasToModelsMapper(dtos);
        return abstractMapper.modelsToDatasMapper(applicationService.create(models));
    }

    // =========================== Read Methods

    protected DomainRestPayload<D> getDistinctValues(
            @RequestParam(defaultValue = "0", required = false) Integer page,
            @RequestParam(defaultValue = "10", required = false) Integer pageSize,
            @RequestParam(required = false) Optional<SortDirectionEnum> sortDirection,
            @RequestParam(required = false) Optional<String[]> sortColumn,
            @RequestParam(required = false) Optional<String> attributeValue,
            @PathVariable String attributeName)
            throws DomainException {
        log.info(
                "Get distinct values for attribute name {} with page {} of size {}",
                attributeValue,
                page,
                pageSize);
        Pageable paging = this.sortBy(page, pageSize, sortDirection, sortColumn);
        return new RestDomainPayloadImpl(
                (PageImpl)
                        applicationService.findDistinctValues(
                                paging, attributeName, attributeValue.orElse(StringUtils.EMPTY)));
    }

    protected Iterable<DataAttribute> getQueryableAttributes() throws DomainException {
        log.info("Get queryable attributes");
        return applicationService.getQueryableAttributes();
    }

    protected D getResourceById(@PathVariable ID id) throws DomainException {
        log.info("Get resource with ID {}", id);
        M fetchedModel = applicationService.getById(id);
        return abstractMapper.modelToDataMapper(fetchedModel);
    }

    protected DomainRestPayload<D> getAllResources(
            @RequestParam(defaultValue = "0", required = false) Integer page,
            @RequestParam(defaultValue = "10", required = false) Integer pageSize,
            @RequestParam(required = false) Optional<SortDirectionEnum> sortDirection,
            @RequestParam(required = false) Optional<String[]> sortColumn)
            throws DomainException {
        log.info("Get all resources with page {} of size {}", page, pageSize);
        Pageable paging = this.sortBy(page, pageSize, sortDirection, sortColumn);
        return new RestDomainPayloadImpl(
                (PageImpl) applicationService.findAll(paging), abstractMapper);
    }

    protected DomainRestPayload<D> getByExample(
            @RequestParam(defaultValue = "0", required = false) Integer page,
            @RequestParam(defaultValue = "10", required = false) Integer pageSize,
            @RequestParam(required = false) Optional<SortDirectionEnum> sortDirection,
            @RequestParam(required = false) Optional<String[]> sortColumn,
            D dto)
            throws DomainException {
        log.info(
                "Get by example for DTO {} with page {} of size {}",
                dto.getClass(),
                page,
                pageSize);
        Pageable paging = this.sortBy(page, pageSize, sortDirection, sortColumn);
        M model = abstractMapper.dataToModelMapper(dto);
        return new RestDomainPayloadImpl(
                (PageImpl) applicationService.getByExample(model, paging), abstractMapper);
    }

    protected Iterable<D> getByExample(D dto) throws DomainException {
        log.info("Get by example for DTO {}", dto.getClass());
        M model = abstractMapper.dataToModelMapper(dto);
        Iterable<M> fetchedModels = applicationService.getByExample(model);
        return abstractMapper.modelsToDatasMapper(fetchedModels);
    }

    protected Iterable<D> getAllByPredicate(String searchQuery) throws DomainException {
        log.info("Get all by predicate with query {} ", searchQuery);
        Iterable<M> fetchedModels = applicationService.getAllByPredicate(searchQuery);
        return abstractMapper.modelsToDatasMapper(fetchedModels);
    }

    protected DomainRestPayload<D> getAllByPredicate(
            @RequestParam(defaultValue = "0", required = false) Integer page,
            @RequestParam(defaultValue = "10", required = false) Integer pageSize,
            @RequestParam(required = false) Optional<SortDirectionEnum> sortDirection,
            @RequestParam(required = false) Optional<String[]> sortColumn,
            String searchQuery)
            throws DomainException {
        log.info(
                "Get all by predicate with query {} with page {} of size {}",
                searchQuery,
                page,
                pageSize);
        Pageable paging = this.sortBy(page, pageSize, sortDirection, sortColumn);
        return new RestDomainPayloadImpl(
                (PageImpl) applicationService.getAllByPredicate(searchQuery, paging),
                abstractMapper);
    }

    protected DomainRestPayload<D> getResourcesByIds(Iterable<ID> ids) throws DomainException {
        log.info("Get resources by IDs in {}", ids);
        return new RestDomainPayloadImpl(
                (PageImpl) applicationService.getAllByIds(ids), abstractMapper);
    }

    // =========================== Update Methods

    protected D updateResource(D dto) throws DomainException {
        log.info("Update resource for DTO {}", dto.getClass());
        M model = abstractMapper.dataToModelMapper(dto);
        return abstractMapper.modelToDataMapper(applicationService.update(model));
    }

    protected D partialUpdateResource(D dto) throws DomainException {
        log.info("Partial Update resource for DTO {} ", dto.getClass());
        M existingModel = applicationService.getById(dto.getId());
        abstractMapper.partialUpdateFromData(dto, existingModel);
        return abstractMapper.modelToDataMapper(applicationService.partialUpdate(existingModel));
    }

    // =========================== Delete Methods

    protected ResponseEntity<Object> deleteResource(ID id) throws DomainException {
        log.info("Delete resource for {}", id);
        applicationService.delete(id);
        return ResponseEntity.noContent().build();
    }

    protected ResponseEntity<Object> deleteResources(Iterable<ID> ids) throws DomainException {
        log.info("Delete resources by IDs in {}", ids);
        applicationService.deleteByIds(ids);
        return ResponseEntity.noContent().build();
    }

    protected Pageable sortBy(
            Integer page,
            Integer pageSize,
            Optional<SortDirectionEnum> sortDirection,
            Optional<String[]> sortColumn) {
        Pageable paging = PageRequest.of(page, pageSize);
        if (sortDirection.isPresent() && sortColumn.isPresent()) {
            paging =
                    PageRequest.of(
                            page,
                            pageSize,
                            Sort.by(
                                    Sort.Direction.valueOf(sortDirection.get().name()),
                                    sortColumn.get()));
        }
        return paging;
    }

    protected void validate(D dto) {
        Set<ConstraintViolation<D>> invalidProperties = validator.validate(dto);
        if (!invalidProperties.isEmpty()) {
            throw new ConstraintViolationException(invalidProperties);
        }
    }

    protected AuthenticatedUserDetails getCurrentUser() {
        return (AuthenticatedUserDetails)
                SecurityContextHolder.getContext().getAuthentication().getPrincipal();
    }
}
