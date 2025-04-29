package fr.sisram.barkousframework.core.spi.model.data.spi;

import fr.sisram.barkousframework.core.spi.model.Identifiable;
import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;

@Schema
public interface DomainPayload<I extends Serializable> extends Identifiable<I> {}
