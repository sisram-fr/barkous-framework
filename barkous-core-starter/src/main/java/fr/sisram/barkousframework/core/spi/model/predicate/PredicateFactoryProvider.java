package fr.sisram.barkousframework.core.spi.model.predicate;

public class PredicateFactoryProvider {
    public static PredicateFactory getFactory(Class<?> fieldType) {
        if (Number.class.isAssignableFrom(fieldType) || fieldType.isPrimitive()) {
            return new NumberPredicateFactory();
        } else if (Boolean.class.equals(fieldType) || boolean.class.equals(fieldType)) {
            return new BooleanPredicateFactory();
        } else if (Enum.class.isAssignableFrom(fieldType)) {
            return new EnumPredicateFactory();
        } else if (String.class.equals(fieldType)) {
            return new StringPredicateFactory();
        }

        throw new UnsupportedOperationException(
                "No PredicateFactory for type: " + fieldType.getSimpleName());
    }
}
