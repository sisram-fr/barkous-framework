// Copyright (c) 2025-2026 sqidram. Licensed under the Apache License, Version 2.0 (see LICENSE).
package com.sqidram.barkousframework.kernel.error;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import lombok.*;

/**
 * The JSON body of every Barkous error answer.
 *
 * <p>The correlation identifier is also written in the logs, so a client error can be found on the
 * server.
 */
@Data
@Builder
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class ErrorPayload {

    private UUID correlationId;

    private Instant timestamp;

    private String message;

    private List<ErrorMessage> errors = new ArrayList<>();

    public static ErrorPayload fromException(String message, BarkousException ex) {
        return ErrorPayload.builder()
                .correlationId(UUID.randomUUID())
                .timestamp(Instant.now())
                .message(message)
                .errors(List.copyOf(ex.getErrorMessages()))
                .build();
    }

    public static ErrorPayload singleError(String message, ErrorMessage errorMessage) {
        return ErrorPayload.builder()
                .correlationId(UUID.randomUUID())
                .timestamp(Instant.now())
                .message(message)
                .errors(List.of(errorMessage))
                .build();
    }
}
