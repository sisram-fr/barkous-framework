package com.sqidram.barkousframework.data.search;

import com.sqidram.barkousframework.kernel.search.SearchCriterion;
import jakarta.persistence.criteria.Expression;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.Map;
import java.util.function.Function;

/** Numeric comparisons, with the value converted to the exact type of the field. */
class NumberPredicateFactory implements PredicateFactory {

    private static final Map<Class<?>, Class<?>> BOXED =
            Map.of(
                    int.class, Integer.class,
                    long.class, Long.class,
                    short.class, Short.class,
                    byte.class, Byte.class,
                    double.class, Double.class,
                    float.class, Float.class);

    private static final Map<Class<?>, Function<String, Number>> PARSERS =
            Map.of(
                    Integer.class, Integer::valueOf,
                    Long.class, Long::valueOf,
                    Short.class, Short::valueOf,
                    Byte.class, Byte::valueOf,
                    Double.class, Double::valueOf,
                    Float.class, Float::valueOf,
                    BigDecimal.class, BigDecimal::new,
                    BigInteger.class, BigInteger::new);

    @Override
    @SuppressWarnings("unchecked")
    public FieldPredicate build(SearchCriterion criterion, Class<?> fieldType) {
        Function<String, Number> parser = PARSERS.get(BOXED.getOrDefault(fieldType, fieldType));
        if (parser == null) {
            throw new UnsupportedOperationException(
                    "Unsupported number type: " + fieldType.getSimpleName());
        }
        Number value = parser.apply(criterion.value().toString().trim());
        return switch (criterion.operator()) {
            case GREATER_OR_EQUAL -> (field, cb) -> cb.ge((Expression<Number>) field, value);
            case GREATER_THAN -> (field, cb) -> cb.gt((Expression<Number>) field, value);
            case LESS_OR_EQUAL -> (field, cb) -> cb.le((Expression<Number>) field, value);
            case LESS_THAN -> (field, cb) -> cb.lt((Expression<Number>) field, value);
            case EQUALS -> (field, cb) -> cb.equal(field, value);
            default -> throw new UnsupportedOperationException("Unsupported operation for Number");
        };
    }
}
