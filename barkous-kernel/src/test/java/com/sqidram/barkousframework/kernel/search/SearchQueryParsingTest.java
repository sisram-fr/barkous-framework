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
}
