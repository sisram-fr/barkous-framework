// Copyright (c) 2025-2026 sqidram. Licensed under the Apache License, Version 2.0 (see LICENSE).
package com.sqidram.barkousframework.archunit.good.billing;

import com.sqidram.barkousframework.archunit.good.billing.internal.TaxCalculator;

/** The public part of the billing module uses its own internal classes. */
public class Billing {
    public long total(long amount) {
        return amount + new TaxCalculator().taxOf(amount);
    }
}
