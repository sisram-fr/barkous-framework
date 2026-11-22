package com.sqidram.barkousframework.ddd.app;

import org.jmolecules.ddd.annotation.Service;

/** A domain service with no Spring annotation. */
@Service
public class PriceCalculator {

    private final TaxRate taxRate;

    public PriceCalculator(TaxRate taxRate) {
        this.taxRate = taxRate;
    }

    public long withTax(long amount) {
        return amount + amount * taxRate.percent() / 100;
    }
}
