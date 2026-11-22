package com.sqidram.barkousframework.archunit.good.billing.internal;

public class TaxCalculator {
    public long taxOf(long amount) {
        return amount / 5;
    }
}
