// Copyright (c) 2025-2026 sqidram. Licensed under the Apache License, Version 2.0 (see LICENSE).
package com.sqidram.barkousframework.data;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.boot.SpringApplication;
import org.springframework.core.env.MapPropertySource;
import org.springframework.core.env.StandardEnvironment;

/** Open-in-view is off by default, and the application can turn it back on. */
class OpenInViewDefaultTest {

    private final OpenInViewDefault processor = new OpenInViewDefault();

    @Test
    void openInViewIsOffByDefault() {
        StandardEnvironment environment = new StandardEnvironment();

        processor.postProcessEnvironment(environment, new SpringApplication());

        assertThat(environment.getProperty(OpenInViewDefault.PROPERTY)).isEqualTo("false");
    }

    @Test
    void theApplicationCanTurnItBackOn() {
        StandardEnvironment environment = new StandardEnvironment();
        environment
                .getPropertySources()
                .addFirst(
                        new MapPropertySource(
                                "application", Map.of(OpenInViewDefault.PROPERTY, "true")));

        processor.postProcessEnvironment(environment, new SpringApplication());

        assertThat(environment.getProperty(OpenInViewDefault.PROPERTY)).isEqualTo("true");
    }
}
