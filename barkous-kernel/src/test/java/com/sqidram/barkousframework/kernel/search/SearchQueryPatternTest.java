// Copyright (c) 2025-2026 sqidram. Licensed under the Apache License, Version 2.0 (see LICENSE).
package com.sqidram.barkousframework.kernel.search;

import static com.sqidram.barkousframework.kernel.search.SearchQueryParser.QUERY_PATTERN;
import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

import java.util.regex.Matcher;
import org.junit.jupiter.api.Test;

public class SearchQueryPatternTest {
    private Matcher match(String input) {
        return QUERY_PATTERN.matcher(input);
    }

    @Test
    void shouldMatchFullPredicateQueryWithOperation() {
        String input = "username:CONTAINS_OPERATOR:alice:AND,";
        Matcher matcher = match(input);

        assertThat(matcher.find()).isTrue();
        assertThat(matcher.group(1)).isEqualTo("username"); // key
        assertThat(matcher.group(3)).isEqualTo("CONTAINS_OPERATOR"); // operator
        assertThat(matcher.group(5)).isEqualTo("alice"); // value
        assertThat(matcher.group(8)).isEqualTo("AND"); // operation
    }

    @Test
    void shouldMatchQueryWithoutExplicitOperation() {
        String input = "age:GREATER_EQUALS_THEN_OPERATOR:30,";
        Matcher matcher = match(input);

        assertThat(matcher.find()).isTrue();
        assertThat(matcher.group(1)).isEqualTo("age");
        assertThat(matcher.group(3)).isEqualTo("GREATER_EQUALS_THEN_OPERATOR");
        assertThat(matcher.group(5)).isEqualTo("30");
        assertThat(matcher.group(8)).isNull(); // no operation
    }

    @Test
    void shouldMatchEnumFieldWithOr() {
        String input = "status:EQUALS_OPERATOR:ACTIVE:OR,";
        Matcher matcher = match(input);

        assertThat(matcher.find()).isTrue();
        assertThat(matcher.group(1)).isEqualTo("status");
        assertThat(matcher.group(3)).isEqualTo("EQUALS_OPERATOR");
        assertThat(matcher.group(5)).isEqualTo("ACTIVE");
        assertThat(matcher.group(8)).isEqualTo("OR");
    }

    @Test
    void shouldNotMatchInvalidSyntax() {
        String[] inputs = {
            "invalid",
            "only:two:",
            "badformat:value",
            "username:CONTAINS_OPERATOR," // missing value
        };

        for (String input : inputs) {
            Matcher matcher = match(input);
            assertThat(matcher.find()).isFalse();
        }
    }

    @Test
    void shouldMatchMultipleCriteriaInSingleString() {
        String input = "username:CONTAINS_OPERATOR:alice:AND,age:GREATER_THAN_OPERATOR:25,";
        Matcher matcher = match(input);

        int count = 0;
        while (matcher.find()) {
            count++;
            assertThat(matcher.group(1)).isNotBlank();
            assertThat(matcher.group(3)).isNotBlank();
            assertThat(matcher.group(5)).isNotBlank();
        }
        assertThat(count).isEqualTo(2);
    }
}
