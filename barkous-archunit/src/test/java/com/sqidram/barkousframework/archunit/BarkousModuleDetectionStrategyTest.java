// Copyright (c) 2025-2026 sqidram. Licensed under the Apache License, Version 2.0 (see LICENSE).
package com.sqidram.barkousframework.archunit;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.springframework.modulith.core.ApplicationModules;
import org.springframework.modulith.core.NamedInterface;

class BarkousModuleDetectionStrategyTest {

    private static final String PACKAGE = "com.sqidram.barkousframework.archunit.";

    /** The fixtures are test classes: import them too. */
    private static ApplicationModules modules(String fixture) {
        return ApplicationModules.of(PACKAGE + fixture, location -> true);
    }

    @BeforeAll
    static void useTheBarkousStrategy() {
        System.setProperty(
                "spring.modulith.detection-strategy",
                BarkousModuleDetectionStrategy.class.getName());
    }

    @Test
    void aModuleMayUseThePublicPartOfAnother() {
        ApplicationModules modules = modules("modules");

        assertThat(modules.stream().map(module -> module.getIdentifier().toString()))
                .containsExactlyInAnyOrder("shop", "billing", "platform");
        modules.verify();
    }

    @Test
    void theAggregatePackageIsPublicButNotTheRepositories() {
        ApplicationModules modules = modules("modules");

        assertThat(
                        modules.getModuleByName("shop").orElseThrow().getNamedInterfaces().stream()
                                .filter(named -> !named.isUnnamed())
                                .map(NamedInterface::getName))
                .containsExactly("domain.aggregate");
    }

    @Test
    void aModuleMayNotUseTheRepositoryOfAnother() {
        ApplicationModules modules = modules("badmodules");

        assertThatThrownBy(modules::verify).hasMessageContaining("CartRepository");
    }
}
