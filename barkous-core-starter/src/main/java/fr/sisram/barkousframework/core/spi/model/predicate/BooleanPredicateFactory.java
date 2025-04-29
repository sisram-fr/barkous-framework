package fr.sisram.barkousframework.core.spi.model.predicate;

import com.querydsl.core.types.dsl.BooleanExpression;
import com.querydsl.core.types.dsl.BooleanPath;
import com.querydsl.core.types.dsl.PathBuilder;

public class BooleanPredicateFactory implements PredicateFactory {
    @Override
    public BooleanExpression build(
            SearchCriteria criteria, PathBuilder<?> entityPath, Class<?> fieldType) {
        BooleanPath path = entityPath.getBoolean(criteria.getKey());
        Boolean value = Boolean.valueOf(criteria.getValue().toString());
        return path.eq(value);
    }
}
