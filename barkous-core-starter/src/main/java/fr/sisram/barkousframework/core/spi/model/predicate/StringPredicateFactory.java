package fr.sisram.barkousframework.core.spi.model.predicate;

import com.querydsl.core.types.dsl.BooleanExpression;
import com.querydsl.core.types.dsl.PathBuilder;
import com.querydsl.core.types.dsl.StringPath;

public class StringPredicateFactory implements PredicateFactory {

    @Override
    public BooleanExpression build(
            SearchCriteria criteria, PathBuilder<?> entityPath, Class<?> fieldType) {
        StringPath path = entityPath.getString(criteria.getKey());
        String value = criteria.getValue().toString();
        return switch (criteria.getOperation()) {
            case CONTAINS_OPERATOR -> path.containsIgnoreCase(value);
            case LIKE_OPERATOR -> path.like("%" + value + "%");
            case START_WITH_OPERATOR -> path.startsWithIgnoreCase(value);
            case END_WITH_OPERATOR -> path.endsWithIgnoreCase(value);
            case EQUALS_OPERATOR -> path.eq(value);
            default -> throw new UnsupportedOperationException("Unsupported operation for String");
        };
    }
}
