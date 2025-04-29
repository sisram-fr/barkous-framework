package fr.sisram.barkousframework.core.spi.model.domain;

import fr.sisram.barkousframework.core.spi.model.Identifiable;
import java.io.Serializable;

public interface DomainModel<I extends Serializable> extends Identifiable<I> {}
