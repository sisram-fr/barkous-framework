// Copyright (c) 2025-2026 sqidram. Licensed under the Apache License, Version 2.0 (see LICENSE).
package com.sqidram.barkousframework.data.mongodb;

import com.sqidram.barkousframework.data.BarkousSearchProperties;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.data.mongodb.autoconfigure.DataMongoAutoConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.data.mongodb.core.MongoOperations;

/** MongoDB search: a {@link MongoSearchFactory} when Spring Data MongoDB is set up. */
@AutoConfiguration(after = DataMongoAutoConfiguration.class)
@ConditionalOnClass(MongoOperations.class)
@ConditionalOnBean(MongoOperations.class)
@EnableConfigurationProperties(BarkousSearchProperties.class)
public class BarkousMongoSearchAutoConfiguration {

    @Bean
    @ConditionalOnMissingBean
    public MongoSearchFactory mongoSearchFactory(
            MongoOperations operations, BarkousSearchProperties properties) {
        return new MongoSearchFactory(operations, properties::toLimits);
    }
}
