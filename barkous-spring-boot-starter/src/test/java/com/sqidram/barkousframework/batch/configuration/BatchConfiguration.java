// Copyright (c) 2025-2026 sqidram. Licensed under the Apache License, Version 2.0 (see LICENSE).
package com.sqidram.barkousframework.batch.configuration;

import org.springframework.context.annotation.Configuration;

/**
 * Spring Batch for the tests. Nothing is declared: Spring Boot sets up the JDBC job repository on
 * the H2 database, as it does in an application.
 */
@Configuration
public class BatchConfiguration {}
