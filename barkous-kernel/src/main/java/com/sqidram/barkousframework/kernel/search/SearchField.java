// Copyright (c) 2025-2026 sqidram. Licensed under the Apache License, Version 2.0 (see LICENSE).
package com.sqidram.barkousframework.kernel.search;

import java.lang.reflect.Field;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.function.Function;
import org.jmolecules.ddd.annotation.ValueObject;

/**
 * One field of a {@link SearchSchema}: its public name, where it is stored, its type and what
 * clients may do with it.
 *
 * <p>Supported types: {@code String}, numbers, {@code Boolean}, enums, {@code LocalDate} and {@code
 * UUID}.
 *
 * @param name public name, used in search queries and sort orders
 * @param path where the value is stored, with dots for nested values
 * @param type value type, primitives are boxed
 * @param operators allowed operators, in the order shown to clients
 * @param sortable whether clients may sort on it
 * @param operatorsDeclared whether the operators were listed in {@link Queryable#operators()}
 */
@ValueObject
public record SearchField(
        String name,
        String path,
        Class<?> type,
        List<ComparisonOperator> operators,
        boolean sortable,
        boolean operatorsDeclared) {

    private static final List<ComparisonOperator> TEXT =
            List.of(
                    ComparisonOperator.EQUALS,
                    ComparisonOperator.LIKE,
                    ComparisonOperator.CONTAINS,
                    ComparisonOperator.STARTS_WITH,
                    ComparisonOperator.ENDS_WITH);

    private static final List<ComparisonOperator> ORDERED =
            List.of(
                    ComparisonOperator.EQUALS,
                    ComparisonOperator.GREATER_THAN,
                    ComparisonOperator.GREATER_OR_EQUAL,
                    ComparisonOperator.LESS_THAN,
                    ComparisonOperator.LESS_OR_EQUAL);

    private static final List<ComparisonOperator> EQUALITY = List.of(ComparisonOperator.EQUALS);

    private static final Map<Class<?>, Class<?>> BOXED =
            Map.of(
                    int.class, Integer.class,
                    long.class, Long.class,
                    short.class, Short.class,
                    byte.class, Byte.class,
                    double.class, Double.class,
                    float.class, Float.class,
                    boolean.class, Boolean.class);

    private static final Map<Class<?>, Function<String, Object>> PARSERS =
            Map.of(
                    String.class, value -> value,
                    Integer.class, Integer::valueOf,
                    Long.class, Long::valueOf,
                    Short.class, Short::valueOf,
                    Byte.class, Byte::valueOf,
                    Double.class, Double::valueOf,
                    Float.class, Float::valueOf,
                    BigDecimal.class, BigDecimal::new,
                    BigInteger.class, BigInteger::new,
                    LocalDate.class, LocalDate::parse);

    public SearchField {
        Objects.requireNonNull(name, "name");
        Objects.requireNonNull(path, "path");
        type = boxed(Objects.requireNonNull(type, "type"));
        operators = List.copyOf(operators);
    }

    /**
     * The field described by a {@link Queryable} annotation.
     *
     * @throws IllegalStateException when the type cannot be searched, or when an operator listed on
     *     the field does not apply to its type
     */
    static SearchField of(Field field) {
        Queryable queryable = field.getAnnotation(Queryable.class);
        String label = field.getDeclaringClass().getSimpleName() + "." + field.getName();
        Class<?> type = boxed(field.getType());
        List<ComparisonOperator> supported = supportedOperators(type);
        if (supported.isEmpty()) {
            throw new IllegalStateException(
                    label + " is @Queryable but its type cannot be searched: " + type.getName());
        }
        List<ComparisonOperator> declared = Arrays.asList(queryable.operators());
        List<ComparisonOperator> wrong =
                declared.stream().filter(operator -> !supported.contains(operator)).toList();
        if (!wrong.isEmpty()) {
            throw new IllegalStateException(
                    label
                            + " lists operators that do not apply to "
                            + type.getSimpleName()
                            + ": "
                            + labels(wrong));
        }
        return new SearchField(
                field.getName(),
                queryable.path().isBlank() ? field.getName() : queryable.path(),
                type,
                declared.isEmpty() ? supported : declared,
                queryable.sortable(),
                !declared.isEmpty());
    }

    /** Whether clients may use this operator on the field. */
    public boolean allows(ComparisonOperator operator) {
        return operators.contains(operator);
    }

    /** Whether the value is text, the only type for autocomplete and text operators. */
    public boolean isText() {
        return String.class.equals(type);
    }

    /**
     * The value of a criterion converted to the field type.
     *
     * @throws InvalidSearchQueryException when the value does not match the type
     */
    public Object convert(Object value) {
        if (type.isInstance(value)) {
            return value;
        }
        String text = value.toString();
        try {
            if (Boolean.class.equals(type)) {
                if (!text.equalsIgnoreCase("true") && !text.equalsIgnoreCase("false")) {
                    throw new IllegalArgumentException("Not a boolean: " + text);
                }
                return Boolean.valueOf(text);
            }
            if (type.isEnum()) {
                return enumConstant(text.trim());
            }
            if (UUID.class.equals(type)) {
                return UUID.fromString(text.trim());
            }
            return PARSERS.get(type).apply(isText() ? text : text.trim());
        } catch (RuntimeException ex) {
            // NumberFormatException, DateTimeParseException, unknown enum constants...
            throw new InvalidSearchQueryException(
                    "The value does not match the attribute type", name, text);
        }
    }

    /** The same field, restricted to what a backend can do. */
    SearchField restrictTo(List<ComparisonOperator> allowed, boolean canSort) {
        List<ComparisonOperator> kept = new ArrayList<>(operators);
        kept.retainAll(allowed);
        return new SearchField(name, path, type, kept, sortable && canSort, operatorsDeclared);
    }

    private Object enumConstant(String text) {
        for (Object constant : type.getEnumConstants()) {
            if (((Enum<?>) constant).name().equals(text)) {
                return constant;
            }
        }
        throw new IllegalArgumentException("Unknown constant: " + text);
    }

    /** The operators that apply to a type, empty when the type cannot be searched. */
    static List<ComparisonOperator> supportedOperators(Class<?> type) {
        Class<?> boxed = boxed(type);
        if (String.class.equals(boxed)) {
            return TEXT;
        }
        if (Number.class.isAssignableFrom(boxed) && PARSERS.containsKey(boxed)
                || LocalDate.class.equals(boxed)) {
            return ORDERED;
        }
        if (Boolean.class.equals(boxed) || boxed.isEnum() || UUID.class.equals(boxed)) {
            return EQUALITY;
        }
        return List.of();
    }

    static String labels(List<ComparisonOperator> operators) {
        return String.join(", ", operators.stream().map(ComparisonOperator::getLabel).toList());
    }

    private static Class<?> boxed(Class<?> type) {
        return BOXED.getOrDefault(type, type);
    }
}
