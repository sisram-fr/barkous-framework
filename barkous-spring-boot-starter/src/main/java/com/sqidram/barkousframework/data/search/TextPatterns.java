// Copyright (c) 2025-2026 sqidram. Licensed under the Apache License, Version 2.0 (see LICENSE).
package com.sqidram.barkousframework.data.search;

import java.util.regex.Pattern;

/**
 * Text patterns of the search operators for storages that match with a regular expression or a
 * wildcard. Every value is taken as it is, except the {@code %} and {@code _} of {@code like}.
 */
public final class TextPatterns {

    private TextPatterns() {}

    /** A regular expression matching the value as plain text. */
    public static String literalRegex(String value) {
        return Pattern.quote(value);
    }

    /**
     * A regular expression for {@code like}: {@code %} is any text, {@code _} is one character,
     * everything else is plain text. It is not anchored: it matches inside the value.
     */
    public static String likeRegex(String value) {
        StringBuilder regex = new StringBuilder();
        StringBuilder plain = new StringBuilder();
        for (char c : value.toCharArray()) {
            if (c == '%' || c == '_') {
                appendQuoted(regex, plain);
                regex.append(c == '%' ? ".*" : ".");
            } else {
                plain.append(c);
            }
        }
        appendQuoted(regex, plain);
        return regex.toString();
    }

    /** A wildcard pattern ({@code *} and {@code ?}) matching the value as plain text. */
    public static String literalWildcard(String value) {
        return value.replace("\\", "\\\\").replace("*", "\\*").replace("?", "\\?");
    }

    /** A wildcard pattern for {@code like}, matching inside the value. */
    public static String likeWildcard(String value) {
        return "*" + literalWildcard(value).replace('%', '*').replace('_', '?') + "*";
    }

    private static void appendQuoted(StringBuilder regex, StringBuilder plain) {
        if (!plain.isEmpty()) {
            regex.append(Pattern.quote(plain.toString()));
            plain.setLength(0);
        }
    }
}
