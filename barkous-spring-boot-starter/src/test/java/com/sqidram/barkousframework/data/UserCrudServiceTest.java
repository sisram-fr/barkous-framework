// Copyright (c) 2025-2026 sqidram. Licensed under the Apache License, Version 2.0 (see LICENSE).
package com.sqidram.barkousframework.data;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.sqidram.barkousframework.data.model.UserEntity;
import com.sqidram.barkousframework.data.model.UserRepository;
import com.sqidram.barkousframework.kernel.error.DomainException;
import com.sqidram.barkousframework.kernel.paging.PageQuery;
import com.sqidram.barkousframework.kernel.paging.PagedResult;
import com.sqidram.barkousframework.kernel.paging.SortOrder;
import com.sqidram.barkousframework.kernel.search.InvalidSearchQueryException;
import com.sqidram.barkousframework.kernel.search.QueryableAttribute;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.context.annotation.Import;

@DataJpaTest
@Import({UserCrudService.class, JpaSearchFactory.class})
class UserCrudServiceTest {

    @Autowired private UserRepository userRepository;
    @Autowired private UserCrudService userService;

    private UserEntity alice;
    private UserEntity bob;

    @BeforeEach
    void setup() {
        alice = userRepository.save(UserEntity.builder().age(28).username("alice").build());
        bob = userRepository.save(UserEntity.builder().age(33).username("bob").build());
        userRepository.save(UserEntity.builder().age(20).username("alex").build());
    }

    @Test
    void searchesWithOneCriterion() {
        List<UserEntity> result = userService.search("username:contains:ali");

        assertThat(result).extracting(UserEntity::getUsername).containsExactly("alice");
    }

    @Test
    void searchesWithSeveralCriteria() {
        assertThat(userService.search("username:contains:ali,age:gte:25"))
                .extracting(UserEntity::getUsername)
                .containsExactly("alice");
        assertThat(userService.search("username:contains:ali:OR,age:gte:25:OR")).hasSize(2);
    }

    @Test
    void searchesOnePageSortedByAQueryableField() {
        PagedResult<UserEntity> page =
                userService.search("age:gte:1", PageQuery.of(0, 2, SortOrder.desc("age")));

        assertThat(page.content())
                .extracting(UserEntity::getUsername)
                .containsExactly("bob", "alice");
        assertThat(page.page().totalElements()).isEqualTo(3);
        assertThat(page.page().totalPages()).isEqualTo(2);
        assertThat(page.sort()).containsExactly(SortOrder.desc("age"));
    }

    @Test
    void refusesToSortOnANonSortableField() {
        assertThatThrownBy(() -> userService.findAll(PageQuery.of(0, 10, SortOrder.asc("active"))))
                .isInstanceOf(InvalidSearchQueryException.class);
        assertThatThrownBy(() -> userService.findAll(PageQuery.of(0, 10, SortOrder.asc("id"))))
                .isInstanceOf(InvalidSearchQueryException.class);
    }

    @Test
    void capsThePageSize() {
        BarkousSearchProperties limits = new BarkousSearchProperties();
        limits.setMaxPageSize(2);
        userService.setSearchProperties(limits);

        PagedResult<UserEntity> page = userService.findAll(PageQuery.of(0, 500));

        assertThat(page.content()).hasSize(2);
        assertThat(page.page().size()).isEqualTo(2);
    }

    @Test
    void refusesTooManyCriteriaAndTooLongValues() {
        BarkousSearchProperties limits = new BarkousSearchProperties();
        limits.setMaxCriteria(1);
        limits.setMaxValueLength(5);
        userService.setSearchProperties(limits);

        assertThatThrownBy(() -> userService.search("username:eq:bob,age:eq:33"))
                .isInstanceOf(InvalidSearchQueryException.class);
        assertThatThrownBy(() -> userService.search("username:eq:toolongvalue"))
                .isInstanceOf(InvalidSearchQueryException.class);
    }

    @Test
    void createsReadsUpdatesAndDeletes() throws DomainException {
        UserEntity bart = userService.create(UserEntity.builder().age(35).username("bart").build());
        assertThat(userService.getById(bart.getId()).getUsername()).isEqualTo("bart");
        assertThat(userService.existsById(bart.getId())).isTrue();

        bart.setUsername("bart_updated");
        assertThat(userService.update(bart).getUsername()).isEqualTo("bart_updated");

        userService.deleteById(bart.getId());
        assertThat(userService.existsById(bart.getId())).isFalse();
    }

    @Test
    void unknownEntityIsADomainError() {
        assertThatThrownBy(() -> userService.getById(999L)).isInstanceOf(DomainException.class);
        UserEntity ghost = UserEntity.builder().id(999L).username("ghost").build();
        assertThatThrownBy(() -> userService.update(ghost)).isInstanceOf(DomainException.class);
    }

    @Test
    void findsByExample() {
        assertThat(userService.findByExample(UserEntity.builder().username("bob").build()))
                .extracting(UserEntity::getId)
                .containsExactly(bob.getId());
    }

    @Test
    void deletesSeveralAndAll() {
        userService.deleteAllById(List.of(alice.getId(), bob.getId()));
        assertThat(userService.count()).isEqualTo(1);

        userService.deleteAll();
        assertThat(userService.count()).isZero();
    }

    @Test
    void listsTheQueryableAttributesWithTheirOperators() {
        List<QueryableAttribute> attributes = userService.getQueryableAttributes();

        assertThat(attributes)
                .extracting(QueryableAttribute::name)
                .containsExactly("username", "age", "active", "status");
        assertThat(attributes.get(1).operators()).contains("gte", "lt");
        assertThat(attributes.get(2).sortable()).isFalse();
    }

    @Test
    void autocompletesOnlyQueryableAttributes() {
        PagedResult<String> values =
                userService.findDistinctValues("username", "al", PageQuery.of(0, 10));

        assertThat(values.content()).containsExactly("alex", "alice");
        assertThat(values.page().totalElements()).isEqualTo(2);
        assertThatThrownBy(() -> userService.findDistinctValues("id", null, PageQuery.of(0, 10)))
                .isInstanceOf(InvalidSearchQueryException.class);
    }
}
