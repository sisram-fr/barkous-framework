package com.sqidram.barkousframework.data.search;

/** Chooses the {@link PredicateFactory} of an attribute type. */
public final class PredicateFactories {

    private static final PredicateFactory NUMBER = new NumberPredicateFactory();
    private static final PredicateFactory BOOLEAN = new BooleanPredicateFactory();
    private static final PredicateFactory ENUM = new EnumPredicateFactory();
    private static final PredicateFactory STRING = new StringPredicateFactory();

    private PredicateFactories() {}

    /**
     * @throws UnsupportedOperationException when the type cannot be searched
     */
    public static PredicateFactory forType(Class<?> fieldType) {
        if (Boolean.class.equals(fieldType) || boolean.class.equals(fieldType)) {
            return BOOLEAN;
        }
        if (Number.class.isAssignableFrom(fieldType) || fieldType.isPrimitive()) {
            return NUMBER;
        }
        if (fieldType.isEnum()) {
            return ENUM;
        }
        if (String.class.equals(fieldType)) {
            return STRING;
        }
        throw new UnsupportedOperationException(
                "No PredicateFactory for type: " + fieldType.getSimpleName());
    }
}
