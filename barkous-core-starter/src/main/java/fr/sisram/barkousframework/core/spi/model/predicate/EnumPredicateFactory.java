package fr.sisram.barkousframework.core.spi.model.predicate;

import com.querydsl.core.types.dsl.BooleanExpression;
import com.querydsl.core.types.dsl.EnumPath;
import com.querydsl.core.types.dsl.PathBuilder;

public class EnumPredicateFactory implements PredicateFactory {
    @Override
    public BooleanExpression build(
            SearchCriteria criteria, PathBuilder<?> entityPath, Class<?> fieldType) {
        EnumPath enumPath =
                entityPath.getEnum(
                        criteria.getKey(),
                        Enum.valueOf((Class<Enum>) fieldType, criteria.getValue().toString())
                                .getDeclaringClass());
        Class<? extends Enum> enumType = (Class<? extends Enum>) fieldType;
        Enum<?> enumValue = Enum.valueOf(enumType, criteria.getValue().toString());

        return switch (criteria.getOperation()) {
            case EQUALS_OPERATOR -> enumPath.eq(enumValue);
            default -> throw new UnsupportedOperationException("Unsupported operation for Enum");
        };
    }
}
