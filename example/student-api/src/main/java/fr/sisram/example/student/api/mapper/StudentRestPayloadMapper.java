package fr.sisram.example.student.api.mapper;

import fr.sisram.barkousframework.core.spi.mapper.AbstractMapper;
import fr.sisram.example.student.api.model.data.StudentDomainPayload;
import fr.sisram.example.student.core.model.domain.StudentDomainModel;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface StudentRestPayloadMapper
        extends AbstractMapper<StudentDomainModel, StudentDomainPayload> {}
