package com.sqidram.barkousframework.archunit.bad.shop;

import com.sqidram.barkousframework.archunit.bad.billing.internal.SecretPricing;

/** Another module that reaches into the internal package of billing. */
public class Checkout {
    public long pay() {
        return new SecretPricing().price();
    }
}
