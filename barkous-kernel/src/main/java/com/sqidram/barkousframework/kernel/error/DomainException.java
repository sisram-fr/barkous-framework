// Copyright (c) 2025-2026 sqidram. Licensed under the Apache License, Version 2.0 (see LICENSE).
package com.sqidram.barkousframework.kernel.error;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * A business rule refused the operation. Answered with a 400 and the messages of the exception.
 *
 * <p>It is a checked exception: callers must decide what to do with a refusal. Use {@link
 * NotFoundException} when the object does not exist.
 */
public class DomainException extends Exception implements BarkousException, Serializable {

    private final List<ErrorMessage> domainErrors;

    public DomainException(List<ErrorMessage> domainErrors) {
        super(summaryOf(domainErrors));
        this.domainErrors = new ArrayList<>(domainErrors);
    }

    public DomainException(ErrorMessage domainErrors) {
        this(List.of(domainErrors));
    }

    public DomainException(String businessErrorMessage, AlertLevel alertLevel) {
        this(new ErrorMessage(businessErrorMessage, alertLevel));
    }

    /** The message of the exception is the text of the refused rules, for logs and tests. */
    private static String summaryOf(List<ErrorMessage> errors) {
        return errors.isEmpty()
                ? "A business rule refused the operation"
                : String.join("; ", errors.stream().map(ErrorMessage::getMessage).toList());
    }

    @Override
    public List<ErrorMessage> getErrorMessages() {
        return this.domainErrors;
    }
}
