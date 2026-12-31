// Copyright (c) 2025-2026 sqidram. Licensed under the Apache License, Version 2.0 (see LICENSE).
package com.sqidram.barkousframework.kernel.search;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.sqidram.barkousframework.kernel.paging.SortOrder;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class SearchSchemaTest {

    enum Level {
        JUNIOR,
        SENIOR
    }

    static class Base {
        @Queryable String createdBy;
    }

    static class Account extends Base {
        @Queryable String login;

        @Queryable(operators = ComparisonOperator.EQUALS, sortable = false)
        String code;

        @Queryable int age;

        @Queryable Level level;

        @Queryable LocalDate since;

        @Queryable UUID reference;

        @Queryable(path = "owner.name")
        String ownerName;

        String passwordHash;
    }

    record WithObject(@Queryable Object anything) {}

    record WithWrongOperator(@Queryable(operators = ComparisonOperator.CONTAINS) int age) {}

    private static final SearchSchema SCHEMA = SearchSchema.of(Account.class);

    @Test
    void onlyAnnotatedFieldsIncludingInheritedOnesAreQueryable() {
        assertThat(SCHEMA.fields())
                .extracting(SearchField::name)
                .containsExactly(
                        "login",
                        "code",
                        "age",
                        "level",
                        "since",
                        "reference",
                        "ownerName",
                        "createdBy");
    }

    @Test
    void theOperatorsDependOnTheType() {
        assertThat(SCHEMA.require("login", null).operators())
                .contains(ComparisonOperator.CONTAINS, ComparisonOperator.LIKE);
        assertThat(SCHEMA.require("age", null).operators())
                .contains(ComparisonOperator.GREATER_OR_EQUAL)
                .doesNotContain(ComparisonOperator.CONTAINS);
        assertThat(SCHEMA.require("since", null).operators())
                .contains(ComparisonOperator.LESS_THAN);
        assertThat(SCHEMA.require("level", null).operators())
                .containsExactly(ComparisonOperator.EQUALS);
    }

    @Test
    void thePathIsTheFieldNameUnlessItIsGiven() {
        assertThat(SCHEMA.require("login", null).path()).isEqualTo("login");
        assertThat(SCHEMA.require("ownerName", null).path()).isEqualTo("owner.name");
    }

    @Test
    void aFieldWithoutAnnotationOrUnknownIsRefused() {
        assertThatThrownBy(() -> SCHEMA.require("passwordHash", null))
                .isInstanceOf(InvalidSearchQueryException.class);
        assertThatThrownBy(() -> SCHEMA.require("nope", null))
                .isInstanceOf(InvalidSearchQueryException.class);
    }

    @Test
    void anOperatorNotListedOnTheFieldIsRefused() {
        assertThat(SCHEMA.require("code", ComparisonOperator.EQUALS).name()).isEqualTo("code");
        assertThatThrownBy(() -> SCHEMA.require("code", ComparisonOperator.LIKE))
                .isInstanceOf(InvalidSearchQueryException.class);
    }

    @Test
    void aQueryIsCheckedAndItsValuesConverted() {
        SearchQuery query =
                SCHEMA.query(
                        "age:gte:18,level:eq:SENIOR:or,since:lt:2024-01-31",
                        List.of(SortOrder.desc("age")),
                        SearchLimits.defaults());

        assertThat(query.conditions())
                .extracting(SearchCondition::value)
                .containsExactly(18, Level.SENIOR, LocalDate.of(2024, 1, 31));
        assertThat(query.conditions().get(1).joinedWithOr()).isTrue();
        assertThat(query.sort())
                .singleElement()
                .satisfies(sort -> {
                    assertThat(sort.field().name()).isEqualTo("age");
                    assertThat(sort.ascending()).isFalse();
                });
    }

    @Test
    void aValueOfTheWrongTypeIsRefused() {
        assertThatThrownBy(() -> SCHEMA.query("age:eq:old", List.of(), SearchLimits.defaults()))
                .isInstanceOf(InvalidSearchQueryException.class);
        assertThatThrownBy(() -> SCHEMA.query("level:eq:BOSS", List.of(), SearchLimits.defaults()))
                .isInstanceOf(InvalidSearchQueryException.class);
        assertThatThrownBy(
                        () -> SCHEMA.query("reference:eq:abc", List.of(), SearchLimits.defaults()))
                .isInstanceOf(InvalidSearchQueryException.class);
    }

    @Test
    void aNonSortableFieldCannotBeSorted() {
        assertThatThrownBy(() -> SCHEMA.sort(List.of(SortOrder.asc("code"))))
                .isInstanceOf(InvalidSearchQueryException.class);
        assertThatThrownBy(() -> SCHEMA.sort(List.of(SortOrder.asc("passwordHash"))))
                .isInstanceOf(InvalidSearchQueryException.class);
    }

    @Test
    void theLimitsAreApplied() {
        SearchLimits small = new SearchLimits(1, 5, 10);

        assertThatThrownBy(() -> SCHEMA.query("age:eq:1,age:eq:2", List.of(), small))
                .hasMessage("Invalid search query");
        assertThatThrownBy(() -> SCHEMA.query("login:eq:toolong", List.of(), small))
                .isInstanceOf(InvalidSearchQueryException.class);
    }

    @Test
    void aTypeThatCannotBeSearchedStopsAtStartup() {
        assertThatThrownBy(() -> SearchSchema.of(WithObject.class))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("anything");
    }

    @Test
    void anOperatorThatDoesNotFitTheTypeStopsAtStartup() {
        assertThatThrownBy(() -> SearchSchema.of(WithWrongOperator.class))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("contains");
    }

    @Test
    void aLimitedBackendKeepsOnlyWhatItCanRun() {
        SearchCapabilities equalityOnly =
                new SearchCapabilities(
                        List.of(ComparisonOperator.EQUALS), false, false, false, false, true);

        SearchSchema restricted = SCHEMA.restrictTo(equalityOnly, "key-value");

        assertThat(restricted.require("login", null).operators())
                .containsExactly(ComparisonOperator.EQUALS);
        assertThat(restricted.require("age", null).sortable()).isFalse();
    }

    @Test
    void aDeclaredOperatorTheBackendCannotRunStopsAtStartup() {
        record Strict(@Queryable(operators = ComparisonOperator.CONTAINS) String name) {}
        SearchCapabilities equalityOnly =
                new SearchCapabilities(
                        List.of(ComparisonOperator.EQUALS), false, false, false, false, true);

        assertThatThrownBy(() -> SearchSchema.of(Strict.class).restrictTo(equalityOnly, "Redis"))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("Strict.name")
                .hasMessageContaining("Redis");
    }

    @Test
    void theAttributesShowTheOperatorLabels() {
        assertThat(SCHEMA.attributes().get(1))
                .isEqualTo(new QueryableAttribute("code", "String", List.of("eq"), false));
    }
}
