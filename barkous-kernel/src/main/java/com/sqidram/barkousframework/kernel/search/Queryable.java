package com.sqidram.barkousframework.kernel.search;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Marks a field that clients may search, sort and autocomplete on.
 *
 * <p>Search is closed by default: a field without this annotation is refused with a 400. Use {@code
 * operators} to allow only some operators, and {@code sortable = false} to forbid sorting.
 */
@Documented
@Target(ElementType.FIELD)
@Retention(RetentionPolicy.RUNTIME)
public @interface Queryable {

    /** Operators allowed on this field. Empty means every operator supported by its type. */
    ComparisonOperator[] operators() default {};

    /** Whether clients may sort on this field. */
    boolean sortable() default true;
}
