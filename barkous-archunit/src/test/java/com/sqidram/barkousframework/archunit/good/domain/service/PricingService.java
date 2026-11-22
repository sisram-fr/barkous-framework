package com.sqidram.barkousframework.archunit.good.domain.service;

import org.jmolecules.ddd.annotation.Service;

@Service
public class PricingService {
    public long price() {
        return 42;
    }
}
