// Copyright (c) 2025-2026 sqidram. Licensed under the Apache License, Version 2.0 (see LICENSE).
package com.sqidram.barkousframework.data.redis;

import com.sqidram.barkousframework.data.BarkousSearchProperties;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.data.redis.autoconfigure.DataRedisRepositoriesAutoConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.data.redis.core.RedisKeyValueTemplate;

/**
 * Redis search: a {@link RedisSearchFactory} when the Spring Data Redis repositories are set up
 * (they create the {@link RedisKeyValueTemplate}).
 */
@AutoConfiguration(after = DataRedisRepositoriesAutoConfiguration.class)
@ConditionalOnClass(RedisKeyValueTemplate.class)
@ConditionalOnBean(RedisKeyValueTemplate.class)
@EnableConfigurationProperties(BarkousSearchProperties.class)
public class BarkousRedisSearchAutoConfiguration {

    @Bean
    @ConditionalOnMissingBean
    public RedisSearchFactory redisSearchFactory(
            RedisKeyValueTemplate template, BarkousSearchProperties properties) {
        return new RedisSearchFactory(template, properties::toLimits);
    }
}
