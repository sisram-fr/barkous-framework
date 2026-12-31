// Copyright (c) 2025-2026 sqidram. Licensed under the Apache License, Version 2.0 (see LICENSE).
package com.sqidram.barkousframework.data.cassandra;

import com.sqidram.barkousframework.data.BarkousSearchProperties;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.data.cassandra.autoconfigure.DataCassandraAutoConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.data.cassandra.core.CassandraOperations;

/** Cassandra search: a {@link CassandraSearchFactory} when Spring Data Cassandra is set up. */
@AutoConfiguration(after = DataCassandraAutoConfiguration.class)
@ConditionalOnClass(CassandraOperations.class)
@ConditionalOnBean(CassandraOperations.class)
@EnableConfigurationProperties(BarkousSearchProperties.class)
public class BarkousCassandraSearchAutoConfiguration {

    @Bean
    @ConditionalOnMissingBean
    public CassandraSearchFactory cassandraSearchFactory(
            CassandraOperations operations, BarkousSearchProperties properties) {
        return new CassandraSearchFactory(operations, properties::toLimits);
    }
}
