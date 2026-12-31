// Copyright (c) 2025-2026 sqidram. Licensed under the Apache License, Version 2.0 (see LICENSE).
package com.sqidram.barkousframework.data.search;

import static org.assertj.core.api.AssertionsForInterfaceTypes.assertThat;

import com.sqidram.barkousframework.data.model.UserEntity;
import com.sqidram.barkousframework.data.model.UserRepository;
import com.sqidram.barkousframework.data.model.UserStatus;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import org.springframework.data.jpa.domain.Specification;

@DataJpaTest
public class UserPredicateIT {

    @Autowired private UserRepository userRepository;

    @Autowired private TestEntityManager testEM;

    @BeforeEach
    public void initData() {
        this.userRepository.save(
                new UserEntity(null, "alice", 25, true, UserStatus.ACTIVE, new ArrayList<>()));
        this.userRepository.save(
                new UserEntity(null, "aline", 30, true, UserStatus.ACTIVE, new ArrayList<>()));
        this.userRepository.save(
                new UserEntity(null, "alex", 15, false, UserStatus.ACTIVE, new ArrayList<>()));
        this.userRepository.save(
                new UserEntity(null, "alejandro", 30, false, UserStatus.BANNED, new ArrayList<>()));
    }

    @Test
    public void shouldFilterUsersByUsername() {
        SearchPredicateBuilder<UserEntity> builder = new SearchPredicateBuilder<>(UserEntity.class);

        builder.and("username", "contains", "ali");

        Specification<UserEntity> predicate = builder.build();

        List<UserEntity> results = userRepository.findAll(predicate);

        assertThat(results).hasSize(2);
    }

    @Test
    public void shouldFilterUsersByAgeAndStatus() {
        SearchPredicateBuilder<UserEntity> builder = new SearchPredicateBuilder<>(UserEntity.class);

        builder.and("age", "gte", 20).and("status", "eq", "ACTIVE");

        Specification<UserEntity> predicate = builder.build();

        List<UserEntity> results = userRepository.findAll(predicate);

        assertThat(results).hasSize(2);
    }

    @Test
    public void shouldFilterUsersByBooleanField() {
        SearchPredicateBuilder<UserEntity> builder = new SearchPredicateBuilder<>(UserEntity.class);

        builder.and("active", "eq", false);

        Specification<UserEntity> predicate = builder.build();

        List<UserEntity> results = userRepository.findAll(predicate);

        assertThat(results).hasSize(2);
    }

    @Test
    public void shouldCombineCriteriaFromLeftToRight() {
        SearchPredicateBuilder<UserEntity> builder = new SearchPredicateBuilder<>(UserEntity.class);

        builder.and("username", "eq", "alex").or("age", "gte", 30);

        assertThat(userRepository.findAll(builder.build()))
                .extracting(UserEntity::getUsername)
                .containsExactlyInAnyOrder("alex", "aline", "alejandro");
    }

    @Test
    public void shouldIgnoreCaseForStartWith() {
        SearchPredicateBuilder<UserEntity> builder = new SearchPredicateBuilder<>(UserEntity.class);

        builder.and("username", "startWith", "AL");

        assertThat(userRepository.findAll(builder.build())).hasSize(4);
    }

    @Test
    public void shouldNotTreatPercentAsAWildcardInContains() {
        SearchPredicateBuilder<UserEntity> builder = new SearchPredicateBuilder<>(UserEntity.class);

        builder.and("username", "contains", "%");

        assertThat(userRepository.findAll(builder.build())).isEmpty();
    }
}
