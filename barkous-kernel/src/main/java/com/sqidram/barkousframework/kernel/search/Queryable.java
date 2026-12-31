// Copyright (c) 2025-2026 sqidram. Licensed under the Apache License, Version 2.0 (see LICENSE).
package com.sqidram.barkousframework.kernel.search;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Marks a field that clients may search, sort and autocomplete on.
 *
 * <p>Put it on the read model that clients see (a {@code @QueryModel} record), not on the storage
 * model. The field name is the public name. {@code path} tells where the value is stored, when it
 * is stored under another name. A ready-made CRUD entity ({@code PersistentEntity}) is its own read
 * model, so it may carry the annotation too.
 *
 * <p>Search is closed by default: a field without this annotation is refused with a 400. Use {@code
 * operators} to allow only some operators, and {@code sortable = false} to forbid sorting.
 *
 * <pre>{@code
 * @QueryModel
 * public record CourseView(
 *         @Queryable String title,
 *         @Queryable(path = "teacher.name") String teacherName) {}
 * }</pre>
 */
@Documented
@Target(ElementType.FIELD)
@Retention(RetentionPolicy.RUNTIME)
public @interface Queryable {

    /** Operators allowed on this field. Empty means every operator supported by its type. */
    ComparisonOperator[] operators() default {};

    /** Whether clients may sort on this field. */
    boolean sortable() default true;

    /**
     * Where the value is stored, with dots for nested values ({@code teacher.name}). Empty means
     * the field name.
     */
    String path() default "";
}
