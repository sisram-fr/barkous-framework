// Copyright (c) 2025-2026 sqidram. Licensed under the Apache License, Version 2.0 (see LICENSE).
package com.sqidram.barkousframework.ddd.app;

import org.springframework.boot.SpringBootConfiguration;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.context.annotation.Bean;

/** An application without component scanning: only the Barkous registrar can find the service. */
@SpringBootConfiguration
@EnableAutoConfiguration
public class DomainServicesTestApplication {

    @Bean
    TaxRate taxRate() {
        return new TaxRate(20);
    }
}
