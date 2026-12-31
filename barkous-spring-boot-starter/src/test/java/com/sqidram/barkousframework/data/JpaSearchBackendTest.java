// Copyright (c) 2025-2026 sqidram. Licensed under the Apache License, Version 2.0 (see LICENSE).
package com.sqidram.barkousframework.data;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.sqidram.barkousframework.data.model.UserEntity;
import com.sqidram.barkousframework.data.model.UserRepository;
import com.sqidram.barkousframework.data.model.UserStatus;
import com.sqidram.barkousframework.kernel.paging.PageQuery;
import com.sqidram.barkousframework.kernel.paging.SortOrder;
import com.sqidram.barkousframework.kernel.search.Queryable;
import com.sqidram.barkousframework.kernel.search.Searcher;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.context.annotation.Import;

/** A read model with its own public names, answered by a JPA entity. */
@DataJpaTest
@Import(JpaSearchFactory.class)
class JpaSearchBackendTest {

    /** The contract clients see: {@code login} is stored in {@code username}. */
    record UserView(
            @Queryable(path = "username") String login,
            @Queryable Integer age,
            @Queryable UserStatus status) {}

    record MissingPath(@Queryable(path = "nickname") String nickname) {}

    record WrongType(@Queryable(path = "age") String age) {}

    record NotNested(@Queryable(path = "username.first") String first) {}

    @Autowired private UserRepository repository;
    @Autowired private JpaSearchFactory searches;

    private Searcher<UserEntity> search;

    @BeforeEach
    void setup() {
        repository.save(
                UserEntity.builder().username("alice").age(28).status(UserStatus.ACTIVE).build());
        repository.save(
                UserEntity.builder().username("bob").age(33).status(UserStatus.BANNED).build());
        repository.save(
                UserEntity.builder().username("alex").age(20).status(UserStatus.ACTIVE).build());
        search = searches.searcher(UserView.class, repository, UserEntity.class);
    }

    @Test
    void clientsUseThePublicNamesAndTheStoragePathsAreQueried() {
        assertThat(
                        search.search("login:startWith:al,status:eq:ACTIVE", PageQuery.of(0, 10))
                                .content())
                .extracting(UserEntity::getUsername)
                .containsExactlyInAnyOrder("alice", "alex");
        assertThat(search.search("", PageQuery.of(0, 10, SortOrder.desc("login"))).content())
                .extracting(UserEntity::getUsername)
                .containsExactly("bob", "alice", "alex");
        assertThat(search.distinctValues("login", "b", PageQuery.of(0, 10)).content())
                .containsExactly("bob");
    }

    @Test
    void negationAndOrBehaveLikeTheInMemoryReference() {
        assertThat(search.list("age:gte:30,login:eq:alex:or"))
                .extracting(UserEntity::getUsername)
                .containsExactlyInAnyOrder("bob", "alex");
        assertThat(search.list("status:eq:ACTIVE,login:eq:alice:andNot"))
                .extracting(UserEntity::getUsername)
                .containsExactly("alex");
    }

    @Test
    void aPathThatDoesNotExistStopsAtStartup() {
        assertThatThrownBy(() -> searches.searcher(MissingPath.class, repository, UserEntity.class))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("nickname")
                .hasMessageContaining("UserEntity");
    }

    @Test
    void aPathOfAnotherTypeStopsAtStartup() {
        assertThatThrownBy(() -> searches.searcher(WrongType.class, repository, UserEntity.class))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("Integer");
    }

    @Test
    void aPathThroughAPlainValueStopsAtStartup() {
        assertThatThrownBy(() -> searches.searcher(NotNested.class, repository, UserEntity.class))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("embedded");
    }
}
