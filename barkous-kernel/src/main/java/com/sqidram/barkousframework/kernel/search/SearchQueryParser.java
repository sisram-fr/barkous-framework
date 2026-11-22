package com.sqidram.barkousframework.kernel.search;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.jspecify.annotations.Nullable;

/**
 * Reads a search query sent by a client.
 *
 * <p>A query is a list of criteria separated by commas, each one {@code
 * field:operator:value[:logic]}, for example {@code name:contains:ali,age:gte:25:or}.
 */
public final class SearchQueryParser {

    private static final String FIELD = "\\w+";
    private static final String OPERATOR = "\\w+";
    private static final String VALUE = "[\\w-\\/ -]+";
    private static final String LOGIC = "\\w+";
    private static final String CRITERIA_SEPARATOR = ",";

    /** One criterion; groups 1, 3, 5 and 8 are the field, operator, value and logic. */
    public static final Pattern QUERY_PATTERN =
            Pattern.compile(
                    String.format("(%s)(:)(%s)(:)(%s)((:)(%s))*,", FIELD, OPERATOR, VALUE, LOGIC));

    private SearchQueryParser() {}

    /**
     * @return the criteria of the query, empty for an empty query
     * @throws InvalidSearchQueryException when an operator is unknown
     */
    public static List<SearchCriterion> parse(@Nullable String query) {
        List<SearchCriterion> criteria = new ArrayList<>();
        if (query == null || query.isBlank()) {
            return criteria;
        }
        Matcher matcher =
                QUERY_PATTERN.matcher(
                        query.endsWith(CRITERIA_SEPARATOR) ? query : query + CRITERIA_SEPARATOR);
        while (matcher.find()) {
            String logic = matcher.group(8);
            criteria.add(
                    new SearchCriterion(
                            matcher.group(1),
                            ComparisonOperator.fromLabel(matcher.group(3)),
                            matcher.group(5),
                            logic == null
                                    ? LogicalOperator.AND
                                    : LogicalOperator.fromLabel(logic)));
        }
        return criteria;
    }
}
