// Copyright (c) 2025-2026 sqidram. Licensed under the Apache License, Version 2.0 (see LICENSE).
package com.sqidram.barkousframework.archunit.bad.shop;

import com.sqidram.barkousframework.archunit.bad.billing.internal.SecretPricing;

/** Another module that reaches into the internal package of billing. */
public class Checkout {
    public long pay() {
        return new SecretPricing().price();
    }
}
