// Copyright (c) 2025-2026 sqidram. Licensed under the Apache License, Version 2.0 (see LICENSE).
package com.sqidram.barkousframework.data.search;

import com.sqidram.barkousframework.kernel.search.SearchField;
import com.sqidram.barkousframework.kernel.search.SearchSchema;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.BiConsumer;
import org.springframework.data.mapping.PersistentProperty;
import org.springframework.data.mapping.PersistentPropertyPath;
import org.springframework.data.mapping.context.MappingContext;

/**
 * Startup checks of a search schema against a Spring Data mapping (MongoDB, Elasticsearch, Neo4j,
 * Cassandra, Redis): every path must exist on the stored type, with the type of the search field.
 */
public final class MappedPaths {

    private static final Map<Class<?>, Class<?>> BOXED =
            Map.of(
                    int.class, Integer.class,
                    long.class, Long.class,
                    short.class, Short.class,
                    byte.class, Byte.class,
                    double.class, Double.class,
                    float.class, Float.class,
                    boolean.class, Boolean.class);

    private MappedPaths() {}

    /** The boxed type of a primitive, or the type itself. */
    public static Class<?> boxed(Class<?> type) {
        return BOXED.getOrDefault(type, type);
    }

    /**
     * Checks every field of the schema and returns the mapped path of each one, by field name.
     *
     * @param storage name of the storage, for the error messages
     * @param check more checks of the storage on the last property of each path
     * @throws IllegalStateException when a path does not exist or has another type
     */
    public static <P extends PersistentProperty<P>> Map<String, PersistentPropertyPath<P>> verify(
            SearchSchema schema,
            MappingContext<?, P> mapping,
            Class<?> storedType,
            String storage,
            BiConsumer<SearchField, P> check) {
        Map<String, PersistentPropertyPath<P>> paths = new LinkedHashMap<>();
        for (SearchField field : schema.fields()) {
            PersistentPropertyPath<P> path;
            try {
                path = mapping.getPersistentPropertyPath(field.path(), storedType);
            } catch (RuntimeException ex) {
                throw new IllegalStateException(
                        describe(schema, field)
                                + ": the path "
                                + field.path()
                                + " does not exist on "
                                + storedType.getSimpleName()
                                + " ("
                                + storage
                                + ")",
                        ex);
            }
            P leaf = path.getLeafProperty();
            if (!boxed(leaf.getType()).equals(field.type())) {
                throw new IllegalStateException(
                        describe(schema, field)
                                + " is a "
                                + field.type().getSimpleName()
                                + " but "
                                + storedType.getSimpleName()
                                + "."
                                + field.path()
                                + " is a "
                                + leaf.getType().getSimpleName());
            }
            check.accept(field, leaf);
            paths.put(field.name(), path);
        }
        return paths;
    }

    /** {@code StudentView.name}, for the error messages. */
    public static String describe(SearchSchema schema, SearchField field) {
        return schema.type().getSimpleName() + "." + field.name();
    }
}
