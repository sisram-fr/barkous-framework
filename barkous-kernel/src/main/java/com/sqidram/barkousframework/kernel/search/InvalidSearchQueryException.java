// Copyright (c) 2025-2026 sqidram. Licensed under the Apache License, Version 2.0 (see LICENSE).
package com.sqidram.barkousframework.kernel.search;

import com.sqidram.barkousframework.kernel.error.AlertLevel;
import com.sqidram.barkousframework.kernel.error.BarkousException;
import com.sqidram.barkousframework.kernel.error.ErrorMessage;
import java.util.List;
import org.jspecify.annotations.Nullable;

/** A search query sent by a client is invalid or not allowed. Answered with a 400. */
public class InvalidSearchQueryException extends RuntimeException implements BarkousException {

    private static final String MESSAGE = "Invalid search query";

    private final transient List<ErrorMessage> errorMessages;

    public InvalidSearchQueryException(
            String reason, @Nullable String field, @Nullable String value) {
        super(MESSAGE);
        this.errorMessages =
                List.of(
                        new ErrorMessage(
                                reason,
                                field == null ? "" : field,
                                value == null ? "" : value,
                                AlertLevel.ERROR));
    }

    public InvalidSearchQueryException(String reason) {
        this(reason, null, null);
    }

    @Override
    public List<ErrorMessage> getErrorMessages() {
        return errorMessages;
    }
}
