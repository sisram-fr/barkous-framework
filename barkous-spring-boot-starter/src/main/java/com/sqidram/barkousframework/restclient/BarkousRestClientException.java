// Copyright (c) 2025-2026 sqidram. Licensed under the Apache License, Version 2.0 (see LICENSE).
package com.sqidram.barkousframework.restclient;

import com.sqidram.barkousframework.kernel.error.AlertLevel;
import com.sqidram.barkousframework.kernel.error.ErrorMessage;
import com.sqidram.barkousframework.kernel.error.InfrastructureException;
import java.util.List;

/** A call to another service failed. Carries the HTTP status of the answer. */
public class BarkousRestClientException extends InfrastructureException {
    private final int code;

    /** HTTP status of the failed call. */
    public int getCode() {
        return code;
    }

    public BarkousRestClientException(List<ErrorMessage> infrastructureErrors, int code) {
        super(infrastructureErrors);
        this.code = code;
    }

    public BarkousRestClientException(ErrorMessage technicalErrorMessage, int code) {
        super(technicalErrorMessage);
        this.code = code;
    }

    public BarkousRestClientException(
            String technicalErrorMessage, AlertLevel alertLevel, int code) {
        super(technicalErrorMessage, alertLevel);
        this.code = code;
    }
}
