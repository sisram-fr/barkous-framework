package fr.sisram.barkousframework.core.spi.model.data;

import com.fasterxml.jackson.annotation.JsonIgnore;
import fr.sisram.barkousframework.core.spi.mapper.AbstractMapper;
import fr.sisram.barkousframework.core.spi.model.Identifiable;
import fr.sisram.barkousframework.core.spi.model.data.spi.DomainPayload;
import fr.sisram.barkousframework.core.spi.model.data.spi.DomainRestPayload;
import fr.sisram.barkousframework.core.spi.model.data.spi.RestPayloadMetadata;
import fr.sisram.barkousframework.core.spi.model.domain.DomainModel;
import fr.sisram.barkousframework.exceptions.contract.DomainException;
import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;
import lombok.Data;
import org.springframework.data.domain.PageImpl;

@Data
public class RestDomainPayloadImpl<
                ID extends Serializable,
                I extends Identifiable<ID>,
                D extends DomainPayload<I>,
                M extends DomainModel<ID>,
                T extends AbstractMapper<M, D>>
        implements DomainRestPayload<D> {

    @Schema public Iterable<?> payload;

    @JsonIgnore private T abstractMapper;

    @Schema private RestPayloadMetadata page;

    public RestDomainPayloadImpl(PageImpl<M> pageImpl, T abstractMapper) throws DomainException {
        this.abstractMapper = abstractMapper;
        this.payload = abstractMapper.modelsToDatasMapper(pageImpl.getContent());
        this.page = new RestDomainMetaDataImpl<ID, M>(pageImpl);
    }

    public RestDomainPayloadImpl(PageImpl<M> pageImpl) throws DomainException {
        this.payload = pageImpl.getContent();
        this.page = new RestDomainMetaDataImpl<ID, M>(pageImpl);
    }
}
