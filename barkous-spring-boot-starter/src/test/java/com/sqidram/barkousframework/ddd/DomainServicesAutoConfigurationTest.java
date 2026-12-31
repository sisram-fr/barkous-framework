// Copyright (c) 2025-2026 sqidram. Licensed under the Apache License, Version 2.0 (see LICENSE).
package com.sqidram.barkousframework.ddd;

import static org.assertj.core.api.Assertions.assertThat;

import com.sqidram.barkousframework.ddd.app.DomainServicesTestApplication;
import com.sqidram.barkousframework.ddd.app.PriceCalculator;
import org.junit.jupiter.api.Test;
import org.springframework.boot.WebApplicationType;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.context.ConfigurableApplicationContext;

class DomainServicesAutoConfigurationTest {

    private static ConfigurableApplicationContext start(String... properties) {
        return new SpringApplicationBuilder(DomainServicesTestApplication.class)
                .web(WebApplicationType.NONE)
                .properties("spring.autoconfigure.exclude=" + excludedFeatures())
                .properties(properties)
                .run();
    }

    /** Only the domain services feature matters here. */
    private static String excludedFeatures() {
        return String.join(
                ",",
                "org.springframework.boot.jdbc.autoconfigure.DataSourceAutoConfiguration",
                "org.springframework.boot.hibernate.autoconfigure.HibernateJpaAutoConfiguration",
                "com.sqidram.barkousframework.batch.BarkousBatchAutoConfiguration",
                "org.springframework.boot.batch.autoconfigure.BatchAutoConfiguration");
    }

    @Test
    void aJMoleculesServiceBecomesABeanWithItsDependencies() {
        try (ConfigurableApplicationContext context = start()) {
            assertThat(context.getBean(PriceCalculator.class).withTax(100)).isEqualTo(120);
        }
    }

    @Test
    void canBeSwitchedOff() {
        try (ConfigurableApplicationContext context =
                start("barkous.domain-services.enabled=false")) {
            assertThat(context.getBeansOfType(PriceCalculator.class)).isEmpty();
        }
    }
}
