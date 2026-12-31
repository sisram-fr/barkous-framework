// Copyright (c) 2025-2026 sqidram. Licensed under the Apache License, Version 2.0 (see LICENSE).
package com.sqidram.example;

import java.time.Duration;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.testcontainers.elasticsearch.ElasticsearchContainer;
import org.testcontainers.junit.jupiter.Container;

/**
 * The Elasticsearch server of the API tests, in Docker. Add {@code @ImportTestcontainers(
 * SearchEngine.class)} to a {@code @SpringBootTest}: the server is started once and shared by every
 * test class.
 */
public interface SearchEngine {

    @Container @ServiceConnection
    ElasticsearchContainer ELASTICSEARCH =
            new ElasticsearchContainer("docker.elastic.co/elasticsearch/elasticsearch:9.5.6")
                    .withEnv("xpack.security.enabled", "false")
                    .withEnv("ES_JAVA_OPTS", "-Xms512m -Xmx512m")
                    // A busy CI runner may need more than the default 2 minutes
                    .withStartupTimeout(Duration.ofMinutes(5));
}
