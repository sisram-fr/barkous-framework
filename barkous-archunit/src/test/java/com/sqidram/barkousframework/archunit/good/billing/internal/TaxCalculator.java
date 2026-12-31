// Copyright (c) 2025-2026 sqidram. Licensed under the Apache License, Version 2.0 (see LICENSE).
package com.sqidram.barkousframework.archunit.good.billing.internal;

public class TaxCalculator {
    public long taxOf(long amount) {
        return amount / 5;
    }
}
