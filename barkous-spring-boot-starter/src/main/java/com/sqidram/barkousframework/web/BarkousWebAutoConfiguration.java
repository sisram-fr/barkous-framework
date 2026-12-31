// Copyright (c) 2025-2026 sqidram. Licensed under the Apache License, Version 2.0 (see LICENSE).
package com.sqidram.barkousframework.web;

import java.util.List;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication;
import org.springframework.boot.webmvc.autoconfigure.WebMvcAutoConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;
import org.springframework.web.servlet.DispatcherServlet;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Web feature: error payloads for every exception ({@link BarkousExceptionHandler}) and {@code
 * PageQuery} controller parameters. Active in servlet web applications.
 */
@AutoConfiguration(before = WebMvcAutoConfiguration.class)
@ConditionalOnWebApplication(type = ConditionalOnWebApplication.Type.SERVLET)
@ConditionalOnClass(DispatcherServlet.class)
public class BarkousWebAutoConfiguration {

    @Bean
    @ConditionalOnMissingBean
    public BarkousExceptionHandler barkousExceptionHandler() {
        return new BarkousExceptionHandler();
    }

    @Bean
    @ConditionalOnMissingBean
    public PageQueryArgumentResolver pageQueryArgumentResolver() {
        return new PageQueryArgumentResolver();
    }

    @Bean
    public WebMvcConfigurer barkousWebMvcConfigurer(PageQueryArgumentResolver pageQueryResolver) {
        return new WebMvcConfigurer() {
            @Override
            public void addArgumentResolvers(List<HandlerMethodArgumentResolver> resolvers) {
                resolvers.add(pageQueryResolver);
            }
        };
    }
}
