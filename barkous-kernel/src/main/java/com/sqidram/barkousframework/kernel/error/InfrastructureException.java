// Copyright (c) 2025-2026 sqidram. Licensed under the Apache License, Version 2.0 (see LICENSE).
package com.sqidram.barkousframework.kernel.error;

import java.util.ArrayList;
import java.util.List;

/**
 * A technical problem: a database, a remote service or a file is not available. Answered with a 500
 * or a 503.
 *
 * <p>It is unchecked: the caller usually cannot do anything about it.
 */
public class InfrastructureException extends RuntimeException implements BarkousException {
    private static final String TECHNICAL_ERROR_MESSAGE = "Infrastructure Exception";
    private final List<ErrorMessage> infrastructureErrors;

    public InfrastructureException(List<ErrorMessage> infrastructureErrors) {
        super(TECHNICAL_ERROR_MESSAGE);
        this.infrastructureErrors = infrastructureErrors;
    }

    public InfrastructureException(ErrorMessage technicalErrorMessage) {
        super(TECHNICAL_ERROR_MESSAGE);
        this.infrastructureErrors = new ArrayList<>();
        this.infrastructureErrors.add(technicalErrorMessage);
    }

    public InfrastructureException(String technicalErrorMessage, AlertLevel alertLevel) {
        super(TECHNICAL_ERROR_MESSAGE);
        this.infrastructureErrors = new ArrayList<>();
        this.infrastructureErrors.add(new ErrorMessage(technicalErrorMessage, alertLevel));
    }

    @Override
    public List<ErrorMessage> getErrorMessages() {
        return this.infrastructureErrors;
    }
}
