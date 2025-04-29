package fr.sisram.barkousframework.core.spi.model.data.spi;

import io.swagger.v3.oas.annotations.media.Schema;

public interface DomainRestPayload<D extends DomainPayload> {
    @Schema
    Iterable<?> getPayload();

    @Schema
    RestPayloadMetadata getPage();
}
