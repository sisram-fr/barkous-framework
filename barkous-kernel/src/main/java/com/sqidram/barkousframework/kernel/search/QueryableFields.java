package com.sqidram.barkousframework.kernel.search;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import org.jspecify.annotations.Nullable;

/** Resolves the {@link Queryable} fields of an entity, including inherited ones. */
public final class QueryableFields {

    private QueryableFields() {}

    /**
     * @return the queryable fields of the type and its superclasses
     */
    public static List<Field> of(Class<?> type) {
        List<Field> fields = new ArrayList<>();
        for (Class<?> current = type;
                current != null && current != Object.class;
                current = current.getSuperclass()) {
            Arrays.stream(current.getDeclaredFields())
                    .filter(field -> field.isAnnotationPresent(Queryable.class))
                    .forEach(fields::add);
        }
        return fields;
    }

    /**
     * @param operator the operator used on the field, {@code null} to only check the field
     * @return the queryable field with this name
     * @throws InvalidSearchQueryException when the field does not exist or is not queryable, or
     *     when the operator is not allowed on it
     */
    public static Field require(Class<?> type, String name, @Nullable ComparisonOperator operator) {
        Field field = find(type, name, "This attribute cannot be searched");
        ComparisonOperator[] allowed = field.getAnnotation(Queryable.class).operators();
        if (operator != null && allowed.length > 0 && !Arrays.asList(allowed).contains(operator)) {
            throw new InvalidSearchQueryException(
                    "This operator is not allowed on this attribute", name, operator.getLabel());
        }
        return field;
    }

    /**
     * @return the queryable field with this name
     * @throws InvalidSearchQueryException when the field is not queryable or not sortable
     */
    public static Field requireSortable(Class<?> type, String name) {
        Field field = find(type, name, "This attribute cannot be sorted");
        if (!field.getAnnotation(Queryable.class).sortable()) {
            throw new InvalidSearchQueryException("This attribute cannot be sorted", name, null);
        }
        return field;
    }

    /**
     * @return the attributes clients may use, with their allowed operators
     */
    public static List<QueryableAttribute> attributes(Class<?> type) {
        return of(type).stream().map(QueryableAttribute::of).toList();
    }

    private static Field find(Class<?> type, String name, String reason) {
        return of(type).stream()
                .filter(candidate -> candidate.getName().equals(name))
                .findFirst()
                .orElseThrow(() -> new InvalidSearchQueryException(reason, name, null));
    }
}
