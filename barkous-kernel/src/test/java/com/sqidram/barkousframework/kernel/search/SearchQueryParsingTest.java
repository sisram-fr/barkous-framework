// Copyright (c) 2025-2026 sqidram. Licensed under the Apache License, Version 2.0 (see LICENSE).
package com.sqidram.barkousframework.kernel.search;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.List;
import org.junit.jupiter.api.Test;

class SearchQueryParsingTest {

    @Test
    void parsesCriteriaWithTheirOperatorsAndLogic() {
        List<SearchCriterion> criteria = SearchQueryParser.parse("name:contains:ali,age:gte:25:or");

        assertThat(criteria)
                .containsExactly(
                        new SearchCriterion(
                                "name", ComparisonOperator.CONTAINS, "ali", LogicalOperator.AND),
                        new SearchCriterion(
                                "age",
                                ComparisonOperator.GREATER_OR_EQUAL,
                                "25",
                                LogicalOperator.OR));
    }

    @Test
    void emptyQueryHasNoCriterion() {
        assertThat(SearchQueryParser.parse("")).isEmpty();
        assertThat(SearchQueryParser.parse(null)).isEmpty();
    }

    @Test
    void unknownOperatorIsAClientError() {
        assertThatThrownBy(() -> SearchQueryParser.parse("name:resembles:ali"))
                .isInstanceOf(InvalidSearchQueryException.class);
    }

    @Test
    void aValueMayHoldDotsAtSignsAndPercents() {
        assertThat(SearchQueryParser.parse("email:eq:ada.lovelace+1@example.org,name:like:Ad%"))
                .extracting(SearchCriterion::value)
                .containsExactly("ada.lovelace+1@example.org", "Ad%");
    }

    @Test
    void aQueryThatDoesNotFollowTheFormIsRefusedNotIgnored() {
        for (String query :
                new String[] {
                    "name", "name:eq", "name:eq:", "name:eq:ali,,age:gt:3", "name:eq:a:b:c"
                }) {
            assertThatThrownBy(() -> SearchQueryParser.parse(query))
                    .as(query)
                    .isInstanceOf(InvalidSearchQueryException.class);
        }
    }
}
