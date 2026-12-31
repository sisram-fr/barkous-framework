// Copyright (c) 2025-2026 sqidram. Licensed under the Apache License, Version 2.0 (see LICENSE).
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
 * field:operator:value[:logic]}, for example {@code name:contains:ali,age:gte:25:or}. A value may
 * hold any character except the two separators, {@code ,} and {@code :}: {@code
 * email:eq:ada.lovelace@example.org} is a valid criterion.
 *
 * <p>A query that does not follow this form is refused: it is never read as an empty query, which
 * would return everything.
 */
public final class SearchQueryParser {

    private static final String FIELD = "\\w+";
    private static final String OPERATOR = "\\w+";
    private static final String VALUE = "[^,:]+";
    private static final String LOGIC = "\\w+";
    private static final String CRITERIA_SEPARATOR = ",";

    /** One criterion; groups 1, 3, 5 and 8 are the field, operator, value and logic. */
    public static final Pattern QUERY_PATTERN =
            Pattern.compile(
                    String.format("(%s)(:)(%s)(:)(%s)((:)(%s))*,", FIELD, OPERATOR, VALUE, LOGIC));

    private SearchQueryParser() {}

    /**
     * @return the criteria of the query, empty for an empty query
     * @throws InvalidSearchQueryException when the query does not follow the form, or when an
     *     operator is unknown
     */
    public static List<SearchCriterion> parse(@Nullable String query) {
        List<SearchCriterion> criteria = new ArrayList<>();
        if (query == null || query.isBlank()) {
            return criteria;
        }
        String criteriaList =
                query.endsWith(CRITERIA_SEPARATOR) ? query : query + CRITERIA_SEPARATOR;
        Matcher matcher = QUERY_PATTERN.matcher(criteriaList);
        int end = 0;
        while (matcher.find()) {
            if (matcher.start() != end) {
                throw notValid();
            }
            end = matcher.end();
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
        if (end != criteriaList.length()) {
            throw notValid();
        }
        return criteria;
    }

    private static InvalidSearchQueryException notValid() {
        return new InvalidSearchQueryException(
                "The search query is not valid: use field:operator:value[:logic], separated by"
                        + " commas");
    }
}
