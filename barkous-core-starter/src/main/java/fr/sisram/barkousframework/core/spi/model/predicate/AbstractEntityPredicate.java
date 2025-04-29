package fr.sisram.barkousframework.core.spi.model.predicate;

import com.querydsl.core.types.dsl.*;
import fr.sisram.barkousframework.core.spi.model.domain.DomainModel;
import fr.sisram.barkousframework.exceptions.contract.InfrastructureException;
import fr.sisram.barkousframework.exceptions.contract.errorpayload.AlertLevel;
import java.io.Serializable;
import java.lang.reflect.Field;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Data
@RequiredArgsConstructor
public class AbstractEntityPredicate<M extends DomainModel<ID>, ID extends Serializable> {

    private final SearchCriteria criteria;

    private final String variableName;

    private final Class<? extends M> type;

    public BooleanExpression getPredicate() {
        log.debug("Get predicate for type {}", type);
        // convert class and its attributes to a list of paths
        PathBuilder<? extends M> entityPath = new PathBuilder<>(type, variableName);
        // select the operator according to the type of the field
        try {
            Field field = this.type.getDeclaredField(this.criteria.getKey());
            PredicateFactory factory = PredicateFactoryProvider.getFactory(field.getType());
            return factory.build(criteria, entityPath, field.getType());

        } catch (NoSuchFieldException ex) {
            log.error("Field type is not string", ex);
            throw new InfrastructureException("Field  not found", AlertLevel.ERROR);
        }
    }
}
