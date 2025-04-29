package fr.sisram.barkousframework.core.spi.model.predicate;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.assertj.core.api.AssertionsForClassTypes.assertThatThrownBy;

import com.querydsl.core.types.Predicate;
import fr.sisram.barkousframework.core.spi.model.predicate.models.UserEntity;
import fr.sisram.barkousframework.exceptions.contract.InfrastructureException;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

@DataJpaTest
public class AbstractEntityPredicateBuilderTest {

    @Test
    void shouldBuildPredicateWithStringEquals() {
        AbstractEntityPredicateBuilder<UserEntity, Long> builder =
                new AbstractEntityPredicateBuilder<>("userEntity", UserEntity.class);
        builder.and("username", "eq", "alice");
        Predicate predicate = builder.build();
        assertThat(predicate).isNotNull();
    }

    @Test
    void shouldBuildPredicateWithNumericComparison() {
        AbstractEntityPredicateBuilder<UserEntity, Long> builder =
                new AbstractEntityPredicateBuilder<>("userEntity", UserEntity.class);
        builder.and("age", "gte", 30);
        Predicate predicate = builder.build();
        assertThat(predicate).isNotNull();
    }

    @Test
    void shouldBuildPredicateWithBooleanField() {
        AbstractEntityPredicateBuilder<UserEntity, Long> builder =
                new AbstractEntityPredicateBuilder<>("userEntity", UserEntity.class);
        builder.and("active", "eq", true);
        Predicate predicate = builder.build();
        assertThat(predicate).isNotNull();
    }

    @Test
    void shouldThrowExceptionWhenFieldNotFound() {
        AbstractEntityPredicateBuilder<UserEntity, Long> builder =
                new AbstractEntityPredicateBuilder<>("userEntity", UserEntity.class);
        builder.and("unknownField", "eq", "value");
        assertThatThrownBy(builder::build)
                .isInstanceOf(InfrastructureException.class)
                .hasMessageContaining("Infrastructure Exception");
    }

    @Test
    void shouldSupportEnumField() {
        AbstractEntityPredicateBuilder<UserEntity, Long> builder =
                new AbstractEntityPredicateBuilder<>("userEntity", UserEntity.class);
        builder.and("status", "eq", "ACTIVE");
        Predicate predicate = builder.build();
        assertThat(predicate).isNotNull();
    }
}
