// Copyright (c) 2025-2026 sqidram. Licensed under the Apache License, Version 2.0 (see LICENSE).
package com.sqidram.barkousframework.data;

import com.sqidram.barkousframework.kernel.error.AlertLevel;
import com.sqidram.barkousframework.kernel.error.ErrorMessage;
import com.sqidram.barkousframework.kernel.error.ErrorPayload;
import com.sqidram.barkousframework.kernel.error.InfrastructureException;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * Answers a violated database constraint with a 400 and an {@link ErrorPayload}. Runs before the
 * catch-all handler of the web feature.
 */
@Slf4j
@RestControllerAdvice
@Order(Ordered.LOWEST_PRECEDENCE - 100)
public class DataExceptionHandler {

    public static final String SUPPRESSED_ERROR_MSG =
            "An internal error occurred. Please contact your administrator for more information. If"
                    + " the problem persists, please contact the support team.";
    public static final String DATA_INTEGRITY_VIOLATION_LABEL =
            "Data Integrity Violation Exception";
    public static final String DATA_INTEGRITY_VIOLATION_MSG = "A constraint has been violated.";
    public static final String UK_ERROR_MSG = "A unique key constraint has been violated";
    public static final String FK_ERROR_MSG = "A foreign key constraint has been violated";

    private static final Pattern CONSTRAINT_NAME = Pattern.compile("[fu]k_\\w+");

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ErrorPayload> handleDataIntegrityViolationException(
            DataIntegrityViolationException exception) {
        log.warn("Data integrity violation: {}", exception.getMessage());
        ErrorPayload errorPayload =
                ErrorPayload.fromException(
                        SUPPRESSED_ERROR_MSG,
                        new InfrastructureException(
                                new ErrorMessage(
                                        DATA_INTEGRITY_VIOLATION_LABEL,
                                        describe(exception),
                                        "",
                                        AlertLevel.ERROR)));
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .contentType(MediaType.APPLICATION_JSON)
                .body(errorPayload);
    }

    private static String describe(DataIntegrityViolationException exception) {
        String detail = String.valueOf(exception.getMessage());
        Matcher matcher = CONSTRAINT_NAME.matcher(detail);
        if (matcher.find()) {
            return matcher.group().startsWith("uk_") ? UK_ERROR_MSG : FK_ERROR_MSG;
        }
        return DATA_INTEGRITY_VIOLATION_MSG;
    }
}
