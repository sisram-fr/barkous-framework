// Copyright (c) 2025-2026 sqidram. Licensed under the Apache License, Version 2.0 (see LICENSE).
package com.sqidram.barkousframework.data;

import jakarta.persistence.EntityManagerFactory;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.hibernate.autoconfigure.HibernateJpaAutoConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Data feature: {@link JpaSearchFactory} for the search, and database errors as {@code
 * ErrorPayload}. Active when Spring Data JPA is present and JPA is set up.
 */
@AutoConfiguration(after = HibernateJpaAutoConfiguration.class)
@ConditionalOnClass(JpaRepository.class)
@ConditionalOnBean(EntityManagerFactory.class)
@EnableConfigurationProperties(BarkousSearchProperties.class)
public class BarkousDataAutoConfiguration {

    @Bean
    @ConditionalOnMissingBean
    public JpaSearchFactory jpaSearchFactory() {
        return new JpaSearchFactory();
    }

    /** Data errors in REST answers, when the web feature is also present. */
    @Configuration(proxyBeanMethods = false)
    @ConditionalOnWebApplication(type = ConditionalOnWebApplication.Type.SERVLET)
    @ConditionalOnClass(name = "org.springframework.web.servlet.DispatcherServlet")
    static class DataWebConfiguration {

        @Bean
        @ConditionalOnMissingBean
        DataExceptionHandler barkousDataExceptionHandler() {
            return new DataExceptionHandler();
        }
    }
}
