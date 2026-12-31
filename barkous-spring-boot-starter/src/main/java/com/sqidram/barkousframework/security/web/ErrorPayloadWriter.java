// Copyright (c) 2025-2026 sqidram. Licensed under the Apache License, Version 2.0 (see LICENSE).
package com.sqidram.barkousframework.security.web;

import com.sqidram.barkousframework.kernel.error.AlertLevel;
import com.sqidram.barkousframework.kernel.error.ErrorMessage;
import com.sqidram.barkousframework.kernel.error.ErrorPayload;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import org.jspecify.annotations.Nullable;
import org.springframework.http.MediaType;
import tools.jackson.databind.json.JsonMapper;

/** Writes security errors with the same {@link ErrorPayload} body as the rest of the API. */
public class ErrorPayloadWriter {

    private final JsonMapper jsonMapper;

    /**
     * @param jsonMapper the mapper of the application, or {@code null} for a default one
     */
    public ErrorPayloadWriter(@Nullable JsonMapper jsonMapper) {
        this.jsonMapper = jsonMapper != null ? jsonMapper : JsonMapper.builder().build();
    }

    void write(HttpServletResponse response, int status, String message, String detail)
            throws IOException {
        if (response.isCommitted()) {
            return;
        }
        response.setStatus(status);
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        ErrorPayload payload =
                ErrorPayload.singleError(message, new ErrorMessage(detail, AlertLevel.ERROR));
        jsonMapper.writeValue(response.getOutputStream(), payload);
    }
}
