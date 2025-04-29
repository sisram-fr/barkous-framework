package fr.sisram.barkousframework.core.spi.model.predicate;

import com.querydsl.core.types.dsl.BooleanExpression;
import com.querydsl.core.types.dsl.NumberPath;
import com.querydsl.core.types.dsl.PathBuilder;

public class NumberPredicateFactory implements PredicateFactory {

    @Override
    public BooleanExpression build(
            SearchCriteria criteria, PathBuilder<?> entityPath, Class<?> fieldType) {
        NumberPath<Integer> path = entityPath.getNumber(criteria.getKey(), Integer.class);
        Integer value = Integer.valueOf(criteria.getValue().toString());

        return switch (criteria.getOperation()) {
            case GREATER_EQUALS_THEN_OPERATOR -> path.goe(value);
            case GREATER_THAN_OPERATOR -> path.gt(value);
            case LESS_EQUALS_THEN_OPERATOR -> path.loe(value);
            case LESS_THAN_OPERATOR -> path.lt(value);
            case EQUALS_OPERATOR -> path.eq(value);
            default -> throw new UnsupportedOperationException("Unsupported operation for Number");
        };
    }
}
