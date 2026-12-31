// Copyright (c) 2025-2026 sqidram. Licensed under the Apache License, Version 2.0 (see LICENSE).
package com.sqidram.example.grading.domain.valueobject;

import com.sqidram.barkousframework.kernel.error.AlertLevel;
import com.sqidram.barkousframework.kernel.error.DomainException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import org.jmolecules.ddd.annotation.ValueObject;

/** A grade out of 20, with at most two decimals: 0, 12.5, 15.75... */
@ValueObject
public record Grade(BigDecimal value) {

    private static final BigDecimal MAX = BigDecimal.valueOf(20);

    /** Use {@link #of}: the constructor only gives the value two decimals. */
    public Grade {
        value = value.setScale(2, RoundingMode.UNNECESSARY);
    }

    /**
     * @throws DomainException when the value is outside 0 to 20 or has more than two decimals
     */
    public static Grade of(BigDecimal value) throws DomainException {
        if (value.signum() < 0 || value.compareTo(MAX) > 0) {
            throw new DomainException("A grade is between 0 and 20: " + value, AlertLevel.ERROR);
        }
        if (value.stripTrailingZeros().scale() > 2) {
            throw new DomainException(
                    "A grade has at most two decimals: " + value, AlertLevel.ERROR);
        }
        return new Grade(value);
    }
}
