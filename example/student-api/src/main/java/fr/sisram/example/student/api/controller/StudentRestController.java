package fr.sisram.example.student.api.controller;

import static fr.sisram.barkousframework.core.spi.restcontroller.CommonUrlNaming.*;

import fr.sisram.barkousframework.core.spi.model.data.spi.DomainRestPayload;
import fr.sisram.barkousframework.core.spi.model.domain.enums.SortDirectionEnum;
import fr.sisram.barkousframework.core.spi.model.meta.DataAttribute;
import fr.sisram.barkousframework.core.spi.restcontroller.DomainRestController;
import fr.sisram.barkousframework.exceptions.contract.DomainException;
import fr.sisram.example.student.api.mapper.StudentRestPayloadMapper;
import fr.sisram.example.student.api.model.data.StudentDomainPayload;
import fr.sisram.example.student.core.domain.StudentDomainService;
import fr.sisram.example.student.core.model.domain.StudentDomainModel;
import jakarta.validation.Validator;
import java.util.List;
import java.util.Optional;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/students")
public class StudentRestController
        extends DomainRestController<
                StudentDomainService,
                StudentDomainPayload,
                Long,
                StudentRestPayloadMapper,
                StudentDomainModel> {

    public StudentRestController(
            StudentDomainService studentDomainService,
            StudentRestPayloadMapper abstractMapper,
            Validator validator) {
        super(studentDomainService, abstractMapper, validator);
    }

    @GetMapping(AUTOCOMPLETE_ENDPOINT_API)
    @Override
    public DomainRestPayload<StudentDomainPayload> getDistinctValues(
            @RequestParam(defaultValue = "0", required = false) Integer page,
            @RequestParam(defaultValue = "10", required = false) Integer pageSize,
            @RequestParam(required = false) Optional<SortDirectionEnum> sortDirection,
            @RequestParam(required = false) Optional<String[]> sortColumn,
            @RequestParam(required = false) Optional<String> attributeValue,
            @PathVariable String attributeName)
            throws DomainException {
        return super.getDistinctValues(
                page, pageSize, sortDirection, sortColumn, attributeValue, attributeName);
    }

    @GetMapping(QUERYABLE_ATTRIBUTES_ENDPOINT_API)
    @Override
    public List<DataAttribute> getQueryableAttributes() throws DomainException {
        return (List<DataAttribute>) super.getQueryableAttributes();
    }

    @GetMapping(SEARCH_ENDPOINT_API)
    @Override
    public List<StudentDomainPayload> getAllByPredicate(
            @RequestParam(required = false) String searchQuery) throws DomainException {
        return (List<StudentDomainPayload>) super.getAllByPredicate(searchQuery);
    }
}
