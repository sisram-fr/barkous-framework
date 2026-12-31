// Copyright (c) 2025-2026 sqidram. Licensed under the Apache License, Version 2.0 (see LICENSE).
package com.sqidram.barkousframework.data.search;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.assertj.core.api.AssertionsForClassTypes.assertThatThrownBy;

import com.sqidram.barkousframework.data.model.UserEntity;
import com.sqidram.barkousframework.kernel.search.InvalidSearchQueryException;
import org.junit.jupiter.api.Test;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.data.jpa.domain.Specification;

@DataJpaTest
public class SearchPredicateBuilderTest {

    @Test
    void shouldBuildPredicateWithStringEquals() {
        SearchPredicateBuilder<UserEntity> builder = new SearchPredicateBuilder<>(UserEntity.class);
        builder.and("username", "eq", "alice");
        Specification<UserEntity> predicate = builder.build();
        assertThat(predicate).isNotNull();
    }

    @Test
    void shouldBuildPredicateWithNumericComparison() {
        SearchPredicateBuilder<UserEntity> builder = new SearchPredicateBuilder<>(UserEntity.class);
        builder.and("age", "gte", 30);
        Specification<UserEntity> predicate = builder.build();
        assertThat(predicate).isNotNull();
    }

    @Test
    void shouldBuildPredicateWithBooleanField() {
        SearchPredicateBuilder<UserEntity> builder = new SearchPredicateBuilder<>(UserEntity.class);
        builder.and("active", "eq", true);
        Specification<UserEntity> predicate = builder.build();
        assertThat(predicate).isNotNull();
    }

    @Test
    void shouldThrowExceptionWhenFieldNotFound() {
        SearchPredicateBuilder<UserEntity> builder = new SearchPredicateBuilder<>(UserEntity.class);
        builder.and("unknownField", "eq", "value");
        assertThatThrownBy(builder::build).isInstanceOf(InvalidSearchQueryException.class);
    }

    @Test
    void shouldSupportEnumField() {
        SearchPredicateBuilder<UserEntity> builder = new SearchPredicateBuilder<>(UserEntity.class);
        builder.and("status", "eq", "ACTIVE");
        Specification<UserEntity> predicate = builder.build();
        assertThat(predicate).isNotNull();
    }
}
