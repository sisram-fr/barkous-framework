package fr.sisram.barkousframework.core.spi.model.predicate;

import com.querydsl.core.types.dsl.BooleanExpression;
import com.querydsl.core.types.dsl.PathBuilder;

public interface PredicateFactory {
    BooleanExpression build(SearchCriteria criteria, PathBuilder<?> entityPath, Class<?> fieldType);
}
