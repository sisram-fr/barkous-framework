package com.sqidram.barkousframework.kernel.search;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.lang.reflect.Field;
import org.junit.jupiter.api.Test;

class QueryableFieldsTest {

    static class Base {
        @Queryable String createdBy;
    }

    static class Account extends Base {
        @Queryable String login;

        @Queryable(operators = ComparisonOperator.EQUALS)
        String code;

        String passwordHash;
    }

    @Test
    void onlyAnnotatedFieldsIncludingInheritedOnesAreQueryable() {
        assertThat(QueryableFields.of(Account.class))
                .extracting(Field::getName)
                .containsExactlyInAnyOrder("login", "code", "createdBy");
    }

    @Test
    void fieldWithoutAnnotationIsRefused() {
        assertThatThrownBy(() -> QueryableFields.require(Account.class, "passwordHash", null))
                .isInstanceOf(InvalidSearchQueryException.class);
    }

    @Test
    void unknownFieldIsRefused() {
        assertThatThrownBy(() -> QueryableFields.require(Account.class, "nope", null))
                .isInstanceOf(InvalidSearchQueryException.class);
    }

    @Test
    void operatorNotListedOnTheFieldIsRefused() {
        assertThat(
                        QueryableFields.require(Account.class, "code", ComparisonOperator.EQUALS)
                                .getName())
                .isEqualTo("code");
        assertThatThrownBy(() ->
                        QueryableFields.require(Account.class, "code", ComparisonOperator.LIKE))
                .isInstanceOf(InvalidSearchQueryException.class);
    }
}
