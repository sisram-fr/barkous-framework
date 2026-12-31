// Copyright (c) 2025-2026 sqidram. Licensed under the Apache License, Version 2.0 (see LICENSE).
package com.sqidram.barkousframework.kernel.search;

import com.sqidram.barkousframework.kernel.paging.PageQuery;
import com.sqidram.barkousframework.kernel.paging.PagedResult;
import java.lang.reflect.Field;
import java.lang.reflect.RecordComponent;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.function.Supplier;
import java.util.regex.Pattern;
import org.jspecify.annotations.Nullable;

/**
 * Runs search queries on objects held in memory. It reads the values by their path, through the
 * record components or the fields.
 *
 * <p>Use it in plain Java tests, or for a small read model kept in memory. It is also the reference
 * behaviour that every other backend follows:
 *
 * <ul>
 *   <li>{@code eq} is exact; {@code contains}, {@code startWith} and {@code endWith} ignore case;
 *       {@code like} keeps case and the {@code %} and {@code _} wildcards of the value.
 *   <li>A condition on a missing value ({@code null}) is false, even when negated, as in SQL.
 *   <li>Missing values come last when sorting.
 * </ul>
 *
 * @param <T> type of the stored objects
 */
public final class InMemorySearchBackend<T> implements SearchBackend<T> {

    private static final Map<Class<?>, Class<?>> BOXED =
            Map.of(
                    int.class, Integer.class,
                    long.class, Long.class,
                    short.class, Short.class,
                    byte.class, Byte.class,
                    double.class, Double.class,
                    float.class, Float.class,
                    boolean.class, Boolean.class);

    private final Class<T> type;
    private final Supplier<? extends Collection<T>> source;

    /**
     * @param type type of the stored objects, used to check the paths at startup
     * @param source the objects, read at each query
     */
    public InMemorySearchBackend(Class<T> type, Supplier<? extends Collection<T>> source) {
        this.type = type;
        this.source = source;
    }

    @Override
    public String name() {
        return "in-memory";
    }

    @Override
    public SearchCapabilities capabilities() {
        return SearchCapabilities.all();
    }

    @Override
    public void verify(SearchSchema schema) {
        for (SearchField field : schema.fields()) {
            Class<?> current = type;
            for (String segment : field.path().split("\\.")) {
                current = memberType(current, segment, field);
            }
            if (!BOXED.getOrDefault(current, current).equals(field.type())) {
                throw new IllegalStateException(
                        schema.type().getSimpleName()
                                + "."
                                + field.name()
                                + " is a "
                                + field.type().getSimpleName()
                                + " but "
                                + type.getSimpleName()
                                + "."
                                + field.path()
                                + " is a "
                                + current.getSimpleName());
            }
        }
    }

    @Override
    public PagedResult<T> search(SearchQuery query, PageQuery page) {
        List<T> all = list(query);
        return PagedResult.of(slice(all, page), page, all.size());
    }

    @Override
    public List<T> list(SearchQuery query) {
        Comparator<T> order = (left, right) -> 0;
        for (SearchSort sort : query.sort()) {
            order = order.thenComparing(sortedBy(sort));
        }
        return source.get().stream().filter(item -> matches(item, query)).sorted(order).toList();
    }

    @Override
    public PagedResult<String> distinctValues(
            SearchField field, @Nullable String prefix, PageQuery page) {
        String start = prefix == null ? "" : prefix.toLowerCase(Locale.ROOT);
        List<String> values =
                source.get().stream()
                        .map(item -> read(item, field.path()))
                        .filter(Objects::nonNull)
                        .map(Object::toString)
                        .filter(value -> value.toLowerCase(Locale.ROOT).startsWith(start))
                        .distinct()
                        .sorted()
                        .toList();
        return PagedResult.of(slice(values, page), page, values.size());
    }

    private boolean matches(T item, SearchQuery query) {
        boolean result = true;
        boolean first = true;
        for (SearchCondition condition : query.conditions()) {
            boolean match = matches(item, condition);
            if (first) {
                result = match;
                first = false;
            } else if (condition.joinedWithOr()) {
                result = result || match;
            } else {
                result = result && match;
            }
        }
        return result;
    }

    private boolean matches(T item, SearchCondition condition) {
        Object value = read(item, condition.field().path());
        if (value == null) {
            return false;
        }
        boolean match = compare(value, condition.operator(), condition.value());
        return condition.negated() != match;
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static boolean compare(Object value, ComparisonOperator operator, Object searched) {
        return switch (operator) {
            case EQUALS -> value.equals(searched);
            case CONTAINS -> lower(value).contains(lower(searched));
            case STARTS_WITH -> lower(value).startsWith(lower(searched));
            case ENDS_WITH -> lower(value).endsWith(lower(searched));
            case LIKE -> like(searched.toString()).matcher(value.toString()).matches();
            case GREATER_THAN -> ((Comparable) value).compareTo(searched) > 0;
            case GREATER_OR_EQUAL -> ((Comparable) value).compareTo(searched) >= 0;
            case LESS_THAN -> ((Comparable) value).compareTo(searched) < 0;
            case LESS_OR_EQUAL -> ((Comparable) value).compareTo(searched) <= 0;
        };
    }

    /** {@code %value%}, where {@code %} and {@code _} of the value are wildcards, as in SQL. */
    private static Pattern like(String value) {
        StringBuilder regex = new StringBuilder(".*");
        for (char character : value.toCharArray()) {
            switch (character) {
                case '%' -> regex.append(".*");
                case '_' -> regex.append('.');
                default -> regex.append(Pattern.quote(String.valueOf(character)));
            }
        }
        return Pattern.compile(regex.append(".*").toString(), Pattern.DOTALL);
    }

    private static String lower(Object value) {
        return value.toString().toLowerCase(Locale.ROOT);
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private Comparator<T> sortedBy(SearchSort sort) {
        Comparator<Comparable> natural = Comparator.naturalOrder();
        Comparator<Comparable> values =
                Comparator.nullsLast(sort.ascending() ? natural : natural.reversed());
        return Comparator.comparing(item -> (Comparable) read(item, sort.field().path()), values);
    }

    private static <E> List<E> slice(List<E> all, PageQuery page) {
        long from = (long) page.number() * page.size();
        if (from >= all.size()) {
            return List.of();
        }
        return all.subList((int) from, (int) Math.min(all.size(), from + page.size()));
    }

    private static @Nullable Object read(Object item, String path) {
        Object current = item;
        for (String segment : path.split("\\.")) {
            if (current == null) {
                return null;
            }
            current = readMember(current, segment);
        }
        return current;
    }

    private static @Nullable Object readMember(Object target, String name) {
        try {
            if (target.getClass().isRecord()) {
                for (RecordComponent component : target.getClass().getRecordComponents()) {
                    if (component.getName().equals(name)) {
                        return component.getAccessor().invoke(target);
                    }
                }
            }
            Field field = findField(target.getClass(), name);
            if (field == null) {
                throw new IllegalStateException(
                        "No " + name + " in " + target.getClass().getSimpleName());
            }
            field.setAccessible(true);
            return field.get(target);
        } catch (ReflectiveOperationException ex) {
            throw new IllegalStateException(
                    "Cannot read " + name + " of " + target.getClass().getSimpleName(), ex);
        }
    }

    private static Class<?> memberType(Class<?> owner, String name, SearchField searched) {
        if (owner.isRecord()) {
            for (RecordComponent component : owner.getRecordComponents()) {
                if (component.getName().equals(name)) {
                    return component.getType();
                }
            }
        }
        Field field = findField(owner, name);
        if (field == null) {
            throw new IllegalStateException(
                    "The path "
                            + searched.path()
                            + " of the search field "
                            + searched.name()
                            + " does not exist: no "
                            + name
                            + " in "
                            + owner.getSimpleName());
        }
        return field.getType();
    }

    private static @Nullable Field findField(Class<?> owner, String name) {
        for (Class<?> current = owner;
                current != null && current != Object.class;
                current = current.getSuperclass()) {
            for (Field field : current.getDeclaredFields()) {
                if (field.getName().equals(name)) {
                    return field;
                }
            }
        }
        return null;
    }
}
