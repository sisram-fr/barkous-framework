// Copyright (c) 2025-2026 sqidram. Licensed under the Apache License, Version 2.0 (see LICENSE).
package com.sqidram.barkousframework.kernel.error;

import java.io.Serializable;
import java.util.Objects;
import lombok.Data;
import lombok.NoArgsConstructor;

/** One error shown to the client: a message, and optionally the field and the value in cause. */
@Data
@NoArgsConstructor
public class ErrorMessage implements Serializable {

    private String message;

    private String field;

    private String value;

    private AlertLevel alertLevel;

    public ErrorMessage(String message, String field, String value, AlertLevel severity) {
        this.setMessage(message);
        this.setSeverity(severity);
        this.field = field;
        this.value = value;
    }

    public ErrorMessage(String message, AlertLevel severity) {
        this.setMessage(message);
        this.setSeverity(severity);
    }

    private void setMessage(String message) {
        this.message = Objects.isNull(message) ? "" : message;
    }

    private void setSeverity(AlertLevel severity) {
        this.alertLevel = Objects.isNull(severity) ? AlertLevel.INFO : severity;
    }
}
