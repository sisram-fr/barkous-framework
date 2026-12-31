// Copyright (c) 2025-2026 sqidram. Licensed under the Apache License, Version 2.0 (see LICENSE).
package com.sqidram.barkousframework.data;

import java.util.Map;
import org.springframework.boot.EnvironmentPostProcessor;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.env.DefaultPropertiesPropertySource;
import org.springframework.core.env.ConfigurableEnvironment;

/**
 * Turns off {@code spring.jpa.open-in-view} by default.
 *
 * <p>Open-in-view keeps the database session open until the HTTP answer is written. It hides lazy
 * loading done outside a transaction, runs SQL from the controllers and keeps a pooled connection
 * for the whole request. In Barkous, every read and write runs in a transaction (command bus, query
 * bus, CRUD service), so it is not needed.
 *
 * <p>The value is a default property: the application can still set {@code
 * spring.jpa.open-in-view=true} in its own configuration.
 */
public class OpenInViewDefault implements EnvironmentPostProcessor {

    static final String PROPERTY = "spring.jpa.open-in-view";

    @Override
    public void postProcessEnvironment(
            ConfigurableEnvironment environment, SpringApplication application) {
        DefaultPropertiesPropertySource.addOrMerge(
                Map.of(PROPERTY, "false"), environment.getPropertySources());
    }
}
