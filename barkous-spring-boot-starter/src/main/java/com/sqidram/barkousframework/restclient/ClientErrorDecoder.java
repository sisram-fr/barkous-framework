// Copyright (c) 2025-2026 sqidram. Licensed under the Apache License, Version 2.0 (see LICENSE).
package com.sqidram.barkousframework.restclient;

import com.sqidram.barkousframework.kernel.error.AlertLevel;
import feign.Response;
import feign.codec.ErrorDecoder;

/** Turns the error answers of a Feign client into {@link BarkousRestClientException}. */
public class ClientErrorDecoder implements ErrorDecoder {
    @Override
    public Exception decode(String methodKey, Response response) {

        return switch (response.status()) {
            case 400 -> new BarkousRestClientException("Bad Request", AlertLevel.ERROR, 400);
            case 404 -> new BarkousRestClientException("Not Found", AlertLevel.ERROR, 404);
            default -> new BarkousRestClientException("Internal Error", AlertLevel.ERROR, 500);
        };
    }
}
