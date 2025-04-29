package fr.sisram.barkousframework.core.spi.domain;

import static org.assertj.core.api.AssertionsForInterfaceTypes.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import fr.sisram.barkousframework.core.spi.model.meta.DataAttribute;
import fr.sisram.barkousframework.core.spi.model.predicate.models.UserEntity;
import fr.sisram.barkousframework.core.spi.model.predicate.repositories.UserRepository;
import fr.sisram.barkousframework.core.spi.repository.EntityManagerContext;
import fr.sisram.barkousframework.exceptions.contract.DomainException;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;

@DataJpaTest
@Import(UserDomainService.class)
class UserDomainServiceTest {

    @Autowired private UserRepository userRepository;

    @Autowired private UserDomainService userService;

    @MockBean private EntityManagerContext entityManagerContext;

    UserEntity user1;
    UserEntity user2;
    UserEntity user3;

    @BeforeEach
    void setup() {
        user1 = userRepository.save(UserEntity.builder().age(28).username("alice").build());
        user2 = userRepository.save(UserEntity.builder().age(33).username("bob").build());
        user3 = userRepository.save(UserEntity.builder().age(20).username("alex").build());
        // Mock entity name
        when(entityManagerContext.getEntityName(UserEntity.class)).thenReturn("userEntity");
    }

    @Test
    void shouldReturnUsersWithPredicateSearch() {
        // search query syntax: key:operator:value
        String query = "username:contains:ali";

        Iterable<UserEntity> result = userService.getAllByPredicate(query);

        assertThat(result).hasSize(1);
        assertThat(result.iterator().next().getUsername()).isEqualTo("alice");
    }

    @Test
    void shouldReturnUsersWithMultiplePredicateSearch() {
        // search query syntax: key:operator:value
        String query = "username:contains:ali,age:gte:25";

        Iterable<UserEntity> result = userService.getAllByPredicate(query);

        assertThat(result).hasSize(1);
        assertThat(result.iterator().next().getUsername()).isEqualTo("alice");
    }

    @Test
    void shouldReturnUsersWithMultipleORPredicateSearch() {
        // search query syntax: key:operator:value
        String query = "username:contains:ali:OR,age:gte:25:OR";

        Iterable<UserEntity> result = userService.getAllByPredicate(query);

        assertThat(result).hasSize(2);
    }

    @Test
    void shouldCreateUser() throws DomainException {
        UserEntity newUser = UserEntity.builder().age(35).username("bart").build();
        UserEntity saved = userService.create(newUser);

        assertThat(saved.getId()).isNotNull();
        assertThat(userRepository.findById(saved.getId())).isPresent();
    }

    @Test
    void shouldFindById() throws Exception {
        UserEntity found = userService.getById(user1.getId());
        assertThat(found.getUsername()).isEqualTo("alice");
    }

    @Test
    void shouldCheckExistenceById() {
        boolean exists = userService.existById(user1.getId());
        assertThat(exists).isTrue();
    }

    @Test
    void shouldFindByExample() throws Exception {
        UserEntity probe = UserEntity.builder().username("bob").build();
        Iterable<UserEntity> result = userService.getByExample(probe);

        assertThat(result).hasSize(1);
        assertThat(result.iterator().next().getUsername()).isEqualTo("bob");
    }

    @Test
    void shouldUpdateEntity() throws Exception {
        user1.setUsername("alice_updated");
        UserEntity updated = userService.update(user1);

        assertThat(updated.getUsername()).isEqualTo("alice_updated");
        assertThat(userRepository.findById(user1.getId()).get().getUsername())
                .isEqualTo("alice_updated");
    }

    @Test
    void shouldDeleteEntityById() throws Exception {
        userService.delete(user2.getId());

        assertThat(userRepository.findById(user2.getId())).isEmpty();
    }

    @Test
    void shouldDeleteEntity() throws Exception {
        userService.delete(user1);

        assertThat(userRepository.existsById(user1.getId())).isFalse();
    }

    @Test
    void shouldThrowOnMissingEntity() {
        Long fakeId = 999L;
        assertThrows(DomainException.class, () -> userService.getById(fakeId));
    }

    @Test
    void shouldReturnQueryableAttributes() throws Exception {
        List<DataAttribute> attributes = List.of(new DataAttribute("username", "String"));
        when(entityManagerContext.getQueryableAttributes(UserEntity.class)).thenReturn(attributes);

        Iterable<DataAttribute> result = userService.getQueryableAttributes();

        assertThat(result).hasSize(1);
        assertThat(result.iterator().next().getAttributeName()).isEqualTo("username");
    }

    @Test
    void shouldReturnModelCount() {
        long count = userService.count();
        assertThat(count).isEqualTo(3);
    }

    @Test
    void shouldDeleteMultipleByIds() {
        userService.deleteByIds(List.of(user1.getId(), user2.getId()));

        assertThat(userRepository.existsById(user1.getId())).isFalse();
        assertThat(userRepository.existsById(user2.getId())).isFalse();
    }

    @Test
    void shouldDeleteAllInBatch() {
        userService.deleteAllInBatch();
        assertThat(userRepository.count()).isEqualTo(0);
    }

    @Test
    void shouldReturnDistinctValues() throws Exception {
        List<String> values = List.of("salah", "ammar");
        when(entityManagerContext.findDistinctValues(
                        "username", "a", Pageable.unpaged(), UserEntity.class))
                .thenReturn(new PageImpl(values));

        Iterable<String> result =
                userService.findDistinctValues(Pageable.unpaged(), "username", "a");

        assertThat(result).containsExactly("salah", "ammar");
        verify(entityManagerContext)
                .findDistinctValues("username", "a", Pageable.unpaged(), UserEntity.class);
    }
}
