// Copyright (c) 2025-2026 sqidram. Licensed under the Apache License, Version 2.0 (see LICENSE).
package com.sqidram.barkousframework.kernel.search;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.sqidram.barkousframework.kernel.paging.CursorPage;
import com.sqidram.barkousframework.kernel.paging.CursorQuery;
import com.sqidram.barkousframework.kernel.paging.PageQuery;
import com.sqidram.barkousframework.kernel.paging.PagedResult;
import com.sqidram.barkousframework.kernel.paging.SortOrder;
import java.util.List;
import org.junit.jupiter.api.Test;

/** The reference behaviour of a search backend, without any storage. */
class InMemorySearchBackendTest {

    record Team(String name) {}

    record Player(String login, Integer age, Team team) {}

    /** The public contract: other names than the stored ones, and a nested value. */
    record PlayerView(
            @Queryable String login,
            @Queryable Integer age,
            @Queryable(path = "team.name") String teamName) {}

    private final List<Player> players =
            List.of(
                    new Player("alice", 25, new Team("Red")),
                    new Player("aline", 30, new Team("Blue")),
                    new Player("alex", 15, new Team("Red")),
                    new Player("al_x", null, new Team("Blue")));

    private final Searcher<Player> search =
            new Searcher<>(
                    SearchSchema.of(PlayerView.class),
                    new InMemorySearchBackend<>(Player.class, () -> players),
                    SearchLimits::defaults);

    private List<String> logins(String filter, SortOrder... sort) {
        return search.search(filter, PageQuery.of(0, 10, sort)).content().stream()
                .map(Player::login)
                .toList();
    }

    @Test
    void textOperatorsIgnoreCaseExceptEqualsAndLike() {
        assertThat(logins("login:startWith:AL")).hasSize(4);
        assertThat(logins("login:contains:LI")).containsExactly("alice", "aline");
        assertThat(logins("login:eq:Alice")).isEmpty();
        assertThat(logins("login:like:l_x")).containsExactly("alex", "al_x");
    }

    @Test
    void conditionsAreCombinedFromLeftToRight() {
        assertThat(logins("login:eq:alex,age:gte:30:or")).containsExactly("aline", "alex");
        assertThat(logins("age:gte:20,login:eq:aline:andNot")).containsExactly("alice");
    }

    @Test
    void aMissingValueNeverMatchesEvenWhenNegated() {
        assertThat(logins("age:lt:100")).doesNotContain("al_x");
        assertThat(logins("age:eq:25:andNot")).containsExactly("aline", "alex");
    }

    @Test
    void aNestedPathIsFollowed() {
        assertThat(logins("teamName:eq:Red")).containsExactly("alice", "alex");
    }

    @Test
    void resultsAreSortedWithMissingValuesLastAndPaged() {
        assertThat(logins("", SortOrder.desc("age")))
                .containsExactly("aline", "alice", "alex", "al_x");

        PagedResult<Player> page = search.search("", PageQuery.of(1, 3, SortOrder.asc("login")));
        assertThat(page.content()).extracting(Player::login).containsExactly("aline");
        assertThat(page.page().totalElements()).isEqualTo(4);
    }

    @Test
    void aCursorReadsEveryResultOnce() {
        CursorPage<Player> first = search.scroll("", CursorQuery.first(3, SortOrder.asc("login")));
        assertThat(first.content())
                .extracting(Player::login)
                .containsExactly("al_x", "alex", "alice");
        assertThat(first.hasNext()).isTrue();

        CursorPage<Player> last =
                search.scroll("", CursorQuery.after(first.next(), 3, SortOrder.asc("login")));
        assertThat(last.content()).extracting(Player::login).containsExactly("aline");
        assertThat(last.hasNext()).isFalse();
    }

    @Test
    void aCursorThatWasNotMadeByTheBackendIsABadRequest() {
        assertThatThrownBy(() -> search.scroll("", CursorQuery.after("not a cursor", 3)))
                .isInstanceOfSatisfying(
                        InvalidSearchQueryException.class,
                        ex ->
                                assertThat(ex.getErrorMessages().getFirst().getMessage())
                                        .isEqualTo("This cursor is not valid"));
    }

    @Test
    void autocompleteListsDistinctTextValues() {
        assertThat(search.distinctValues("teamName", "r", PageQuery.of(0, 10)).content())
                .containsExactly("Red");
        assertThatThrownBy(() -> search.distinctValues("age", null, PageQuery.of(0, 10)))
                .isInstanceOf(InvalidSearchQueryException.class);
    }

    @Test
    void anUnpagedSearchNeedsACondition() {
        assertThat(search.list("age:gte:25")).hasSize(2);
        assertThatThrownBy(() -> search.list("")).isInstanceOf(InvalidSearchQueryException.class);
    }

    @Test
    void aPathThatDoesNotExistStopsAtStartup() {
        record Wrong(@Queryable(path = "team.label") String teamName) {}

        assertThatThrownBy(() ->
                        new Searcher<>(
                                SearchSchema.of(Wrong.class),
                                new InMemorySearchBackend<>(Player.class, () -> players),
                                SearchLimits::defaults))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("team.label");
    }

    @Test
    void aPathOfAnotherTypeStopsAtStartup() {
        record Wrong(@Queryable(path = "age") String age) {}

        assertThatThrownBy(() ->
                        new Searcher<>(
                                SearchSchema.of(Wrong.class),
                                new InMemorySearchBackend<>(Player.class, () -> players),
                                SearchLimits::defaults))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("Integer");
    }
}
