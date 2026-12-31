// Copyright (c) 2025-2026 sqidram. Licensed under the Apache License, Version 2.0 (see LICENSE).
package com.sqidram.example.grading.domain.valueobject;

import com.sqidram.barkousframework.kernel.error.AlertLevel;
import com.sqidram.barkousframework.kernel.error.DomainException;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.jmolecules.ddd.annotation.ValueObject;

/** A term of a school year, written {@code 2026-T1}: the year, then term 1, 2 or 3. */
@ValueObject
public record Term(int year, int number) {

    private static final Pattern FORMAT = Pattern.compile("^(\\d{4})-T([1-3])$");

    /**
     * @throws DomainException when the text is not like {@code 2026-T1}
     */
    public static Term of(String text) throws DomainException {
        Matcher matcher = FORMAT.matcher(text.trim());
        if (!matcher.matches()) {
            throw new DomainException(
                    "A term is written like 2026-T1 (term 1 to 3): " + text, AlertLevel.ERROR);
        }
        return new Term(Integer.parseInt(matcher.group(1)), Integer.parseInt(matcher.group(2)));
    }

    @Override
    public String toString() {
        return year + "-T" + number;
    }
}
