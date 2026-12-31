// Copyright (c) 2025-2026 sqidram. Licensed under the Apache License, Version 2.0 (see LICENSE).
package com.sqidram.barkousframework.data.neo4j;

import com.sqidram.barkousframework.data.BarkousSearchProperties;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.data.neo4j.autoconfigure.DataNeo4jAutoConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.data.neo4j.core.Neo4jClient;
import org.springframework.data.neo4j.core.Neo4jOperations;
import org.springframework.data.neo4j.core.mapping.Neo4jMappingContext;

/** Neo4j search: a {@link Neo4jSearchFactory} when Spring Data Neo4j is set up. */
@AutoConfiguration(after = DataNeo4jAutoConfiguration.class)
@ConditionalOnClass(Neo4jOperations.class)
@ConditionalOnBean({Neo4jOperations.class, Neo4jClient.class, Neo4jMappingContext.class})
@EnableConfigurationProperties(BarkousSearchProperties.class)
public class BarkousNeo4jSearchAutoConfiguration {

    @Bean
    @ConditionalOnMissingBean
    public Neo4jSearchFactory neo4jSearchFactory(
            Neo4jOperations operations,
            Neo4jClient client,
            Neo4jMappingContext mapping,
            BarkousSearchProperties properties) {
        return new Neo4jSearchFactory(operations, client, mapping, properties::toLimits);
    }
}
