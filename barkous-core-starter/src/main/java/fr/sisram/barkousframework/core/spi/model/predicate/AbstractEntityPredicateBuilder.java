package fr.sisram.barkousframework.core.spi.model.predicate;

import com.querydsl.core.BooleanBuilder;
import com.querydsl.core.types.Predicate;
import fr.sisram.barkousframework.core.spi.model.domain.DomainModel;
import fr.sisram.barkousframework.core.spi.model.meta.OperationOperator;
import fr.sisram.barkousframework.core.spi.model.meta.SearchOperator;
import fr.sisram.barkousframework.exceptions.contract.InfrastructureException;
import fr.sisram.barkousframework.exceptions.contract.errorpayload.AlertLevel;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.util.CollectionUtils;

@Data
@Slf4j
public class AbstractEntityPredicateBuilder<M extends DomainModel<ID>, ID extends Serializable> {

    private final String variableName;
    private final Class<M> typeParameterClass;
    private List<SearchCriteria> params;

    public AbstractEntityPredicateBuilder(String variableName, Class<M> typeParameterClass) {
        this.params = new ArrayList<>();
        this.variableName = variableName;
        this.typeParameterClass = typeParameterClass;
    }

    public AbstractEntityPredicateBuilder<M, ID> and(String key, String operation, Object value) {
        params.add(
                new SearchCriteria(
                        key, SearchOperator.getOperator(operation), value, OperationOperator.AND));
        return this;
    }

    public AbstractEntityPredicateBuilder<M, ID> or(String key, String operation, Object value) {
        params.add(
                new SearchCriteria(
                        key, SearchOperator.getOperator(operation), value, OperationOperator.OR));
        return this;
    }

    public AbstractEntityPredicateBuilder<M, ID> andNot(
            String key, String operation, Object value) {
        params.add(
                new SearchCriteria(
                        key,
                        SearchOperator.getOperator(operation),
                        value,
                        OperationOperator.AND_NOT));
        return this;
    }

    public AbstractEntityPredicateBuilder<M, ID> with(
            String key, String operation, Object value, String operationOperation) {
        log.debug("Construct with for {}{}{}", key, operation, value);
        params.add(
                new SearchCriteria(
                        key,
                        SearchOperator.getOperator(operation),
                        value,
                        OperationOperator.getOperator(operationOperation)));
        return this;
    }

    public Predicate build() {
        log.debug("Building predicate");
        if (CollectionUtils.isEmpty(params)) {
            throw new InfrastructureException(
                    "Predicate parameters cannot be null", AlertLevel.ERROR);
        }
        BooleanBuilder booleanBuilder = new BooleanBuilder();
        for (SearchCriteria param : params) {
            AbstractEntityPredicate<M, ID> predicate =
                    new AbstractEntityPredicate<>(param, variableName, typeParameterClass);
            switch (param.getOperationOperator()) {
                case AND_NOT -> booleanBuilder.andNot(predicate.getPredicate());
                case OR -> booleanBuilder.or(predicate.getPredicate());
                case OR_NOT -> booleanBuilder.orNot(predicate.getPredicate());
                default -> booleanBuilder.and(predicate.getPredicate());
            }
        }
        return booleanBuilder.getValue();
    }
}
