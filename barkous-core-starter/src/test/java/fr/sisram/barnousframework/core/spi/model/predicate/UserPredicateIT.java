package fr.sisram.barkousframework.core.spi.model.predicate;

import static org.assertj.core.api.AssertionsForInterfaceTypes.assertThat;

import com.querydsl.core.types.Predicate;
import fr.sisram.barkousframework.core.spi.model.predicate.models.UserEntity;
import fr.sisram.barkousframework.core.spi.model.predicate.models.UserStatus;
import fr.sisram.barkousframework.core.spi.model.predicate.repositories.UserRepository;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;

@DataJpaTest
public class UserPredicateIT {

    @Autowired private UserRepository userRepository;

    @Autowired private TestEntityManager testEM;

    @BeforeEach
    public void initData() {
        this.userRepository.save(new UserEntity(null, "alice", 25, true, UserStatus.ACTIVE));
        this.userRepository.save(new UserEntity(null, "aline", 30, true, UserStatus.ACTIVE));
        this.userRepository.save(new UserEntity(null, "alex", 15, false, UserStatus.ACTIVE));
        this.userRepository.save(new UserEntity(null, "alejandro", 30, false, UserStatus.BANNED));
    }

    @Test
    public void shouldFilterUsersByUsername() {
        AbstractEntityPredicateBuilder<UserEntity, Long> builder =
                new AbstractEntityPredicateBuilder<>("userEntity", UserEntity.class);

        builder.and("username", "contains", "ali");

        Predicate predicate = builder.build();

        List<UserEntity> results = (List<UserEntity>) userRepository.findAll(predicate);

        assertThat(results).hasSize(2);
    }

    @Test
    public void shouldFilterUsersByAgeAndStatus() {
        AbstractEntityPredicateBuilder<UserEntity, Long> builder =
                new AbstractEntityPredicateBuilder<>("userEntity", UserEntity.class);

        builder.and("age", "gte", 20).and("status", "eq", "ACTIVE");

        Predicate predicate = builder.build();

        List<UserEntity> results = (List<UserEntity>) userRepository.findAll(predicate);

        assertThat(results).hasSize(2);
    }

    @Test
    public void shouldFilterUsersByBooleanField() {
        AbstractEntityPredicateBuilder<UserEntity, Long> builder =
                new AbstractEntityPredicateBuilder<>("userEntity", UserEntity.class);

        builder.and("active", "eq", false);

        Predicate predicate = builder.build();

        List<UserEntity> results = (List<UserEntity>) userRepository.findAll(predicate);

        assertThat(results).hasSize(2);
    }
}
