// Copyright (c) 2025-2026 sqidram. Licensed under the Apache License, Version 2.0 (see LICENSE).
package com.sqidram.barkousframework.data;

import static org.assertj.core.api.Assertions.assertThat;

import com.sqidram.barkousframework.kernel.error.ErrorPayload;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

class DataExceptionHandlerTest {

    private final DataExceptionHandler handler = new DataExceptionHandler();

    @Test
    void uniqueKeyViolationIsABadRequest() {
        ResponseEntity<ErrorPayload> response =
                handler.handleDataIntegrityViolationException(
                        new DataIntegrityViolationException("violates uk_student_email"));

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(response.getBody().getMessage())
                .isEqualTo(DataExceptionHandler.SUPPRESSED_ERROR_MSG);
        assertThat(response.getBody().getErrors().get(0).getMessage())
                .isEqualTo(DataExceptionHandler.DATA_INTEGRITY_VIOLATION_LABEL);
        assertThat(response.getBody().getErrors().get(0).getField())
                .isEqualTo(DataExceptionHandler.UK_ERROR_MSG);
    }

    @Test
    void foreignKeyAndUnnamedViolationsAreDescribed() {
        assertThat(field("violates fk_student_school"))
                .isEqualTo(DataExceptionHandler.FK_ERROR_MSG);
        assertThat(field("constraint violated"))
                .isEqualTo(DataExceptionHandler.DATA_INTEGRITY_VIOLATION_MSG);
    }

    private String field(String message) {
        return handler.handleDataIntegrityViolationException(
                        new DataIntegrityViolationException(message))
                .getBody()
                .getErrors()
                .get(0)
                .getField();
    }
}
