// Copyright (c) 2025-2026 sqidram. Licensed under the Apache License, Version 2.0 (see LICENSE).
package com.sqidram.barkousframework.data;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.sqidram.barkousframework.data.model.UserEntity;
import com.sqidram.barkousframework.data.model.UserRepository;
import com.sqidram.barkousframework.kernel.error.DomainException;
import com.sqidram.barkousframework.kernel.paging.PageQuery;
import java.util.List;
import java.util.Set;
import org.hibernate.LazyInitializationException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

/**
 * The CRUD service opens its own transactions and loads the lazy relations it is asked to, as the
 * controller works on detached entities. No transaction wraps these tests.
 */
@DataJpaTest
@Transactional(propagation = Propagation.NOT_SUPPORTED)
@Import({
    JpaCrudServiceTransactionTest.FetchingUserService.class,
    JpaCrudServiceTransactionTest.PlainUserService.class,
    JpaSearchFactory.class
})
class JpaCrudServiceTransactionTest {

    /** Loads the nicknames. No {@code @Transactional}: the base class gives it. */
    @Service
    static class FetchingUserService extends JpaCrudService<UserRepository, UserEntity, Long> {

        FetchingUserService(UserRepository repository, JpaSearchFactory support) {
            super(repository, support);
        }

        @Override
        protected Set<String> fetchedRelations() {
            return Set.of("nicknames");
        }
    }

    /** Does not load the nicknames. */
    @Service
    static class PlainUserService extends JpaCrudService<UserRepository, UserEntity, Long> {

        PlainUserService(UserRepository repository, JpaSearchFactory support) {
            super(repository, support);
        }
    }

    @Autowired private UserRepository repository;
    @Autowired private FetchingUserService fetchingService;
    @Autowired private PlainUserService plainService;

    @AfterEach
    void cleanUp() {
        repository.deleteAll();
    }

    private Long ada() throws DomainException {
        return fetchingService
                .create(
                        UserEntity.builder()
                                .username("ada")
                                .age(36)
                                .nicknames(List.of("Countess", "Enchantress"))
                                .build())
                .getId();
    }

    @Test
    void theListedRelationsAreLoadedBeforeTheEntityLeavesTheService() throws DomainException {
        Long id = ada();

        assertThat(fetchingService.getById(id).getNicknames())
                .containsExactlyInAnyOrder("Countess", "Enchantress");
        assertThat(fetchingService.findAll(PageQuery.of(0, 10)).content())
                .singleElement()
                .satisfies(user -> assertThat(user.getNicknames()).hasSize(2));
        assertThat(fetchingService.search("username:eq:ada"))
                .singleElement()
                .satisfies(user -> assertThat(user.getNicknames()).hasSize(2));
    }

    @Test
    void aLazyRelationThatIsNotListedCannotBeReadOutsideTheService() throws DomainException {
        Long id = ada();

        UserEntity user = plainService.getById(id);

        assertThatThrownBy(() -> user.getNicknames().size())
                .isInstanceOf(LazyInitializationException.class);
    }

    @Test
    void aDetachedEntityIsUpdatedWithItsRelations() throws DomainException {
        UserEntity user = fetchingService.getById(ada());
        user.setAge(37);
        user.setNicknames(List.of("Countess"));

        fetchingService.update(user);

        UserEntity stored = fetchingService.getById(user.getId());
        assertThat(stored.getAge()).isEqualTo(37);
        assertThat(stored.getNicknames()).containsExactly("Countess");
    }
}
