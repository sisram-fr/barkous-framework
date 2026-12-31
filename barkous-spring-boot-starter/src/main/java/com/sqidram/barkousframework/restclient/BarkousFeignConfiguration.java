// Copyright (c) 2025-2026 sqidram. Licensed under the Apache License, Version 2.0 (see LICENSE).
package com.sqidram.barkousframework.restclient;

import feign.codec.ErrorDecoder;
import org.springframework.context.annotation.Bean;

/**
 * Feign configuration turning error responses into {@link BarkousRestClientException}. Use it with
 * {@code @FeignClient(configuration = BarkousFeignConfiguration.class)}.
 */
public class BarkousFeignConfiguration {

    @Bean
    public ErrorDecoder clientErrorDecoder() {
        return new ClientErrorDecoder();
    }
}
