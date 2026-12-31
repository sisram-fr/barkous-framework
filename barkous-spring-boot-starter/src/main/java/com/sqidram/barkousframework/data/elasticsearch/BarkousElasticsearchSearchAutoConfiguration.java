// Copyright (c) 2025-2026 sqidram. Licensed under the Apache License, Version 2.0 (see LICENSE).
package com.sqidram.barkousframework.data.elasticsearch;

import com.sqidram.barkousframework.data.BarkousSearchProperties;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.data.elasticsearch.autoconfigure.DataElasticsearchAutoConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.data.elasticsearch.core.ElasticsearchOperations;

/**
 * Elasticsearch search: an {@link ElasticsearchSearchFactory} when Spring Data Elasticsearch is set
 * up.
 */
@AutoConfiguration(after = DataElasticsearchAutoConfiguration.class)
@ConditionalOnClass(ElasticsearchOperations.class)
@ConditionalOnBean(ElasticsearchOperations.class)
@EnableConfigurationProperties(BarkousSearchProperties.class)
public class BarkousElasticsearchSearchAutoConfiguration {

    @Bean
    @ConditionalOnMissingBean
    public ElasticsearchSearchFactory elasticsearchSearchFactory(
            ElasticsearchOperations operations, BarkousSearchProperties properties) {
        return new ElasticsearchSearchFactory(operations, properties::toLimits);
    }
}
