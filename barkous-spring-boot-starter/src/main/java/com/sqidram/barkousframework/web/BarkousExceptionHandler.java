// Copyright (c) 2025-2026 sqidram. Licensed under the Apache License, Version 2.0 (see LICENSE).
package com.sqidram.barkousframework.web;

import com.sqidram.barkousframework.kernel.error.AlertLevel;
import com.sqidram.barkousframework.kernel.error.BarkousException;
import com.sqidram.barkousframework.kernel.error.DomainException;
import com.sqidram.barkousframework.kernel.error.ErrorMessage;
import com.sqidram.barkousframework.kernel.error.ErrorPayload;
import com.sqidram.barkousframework.kernel.error.InfrastructureException;
import com.sqidram.barkousframework.kernel.error.NotFoundException;
import com.sqidram.barkousframework.kernel.search.InvalidSearchQueryException;
import jakarta.validation.ConstraintViolationException;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.util.CollectionUtils;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.ServletWebRequest;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.NoHandlerFoundException;

/**
 * Turns every exception thrown by a controller into an {@link ErrorPayload} with the right status:
 * 400 for invalid input and refused rules, 404 when an object does not exist, 500 or 503 for
 * technical errors.
 *
 * <p>It runs last, so the handlers of the application and of the other features win. Unexpected
 * errors are logged with their correlation identifier and their details are never sent to the
 * client.
 */
@Slf4j
@RestControllerAdvice
@Order(Ordered.LOWEST_PRECEDENCE)
public class BarkousExceptionHandler {
    public static final String SUPPRESSED_ERROR_MSG =
            "An internal error occurred. Please contact your administrator for more information. If"
                    + " the problem persists, please contact the support team.";
    public static final String TECHNICAL_ERROR_MSG =
            "A technical error occurred. Please contact your administrator for more information. If"
                    + " the problem persists, please contact the support team. Technical details:";
    public static final String BUSINESS_ERROR_MSG =
            "A business error occurred. Please contact your administrator for more information.";
    public static final String RESOURCE_NOT_FOUND_MSG = "The resource was not found";
    public static final String MISSING_PARAMETER_MESSAGE = "Missing parameter";
    public static final String MISMATCH_PARAMETER_MESSAGE = "Mismatch parameter";
    public static final String INVALID_SEARCH_MSG = "The search query is invalid.";

    @ExceptionHandler({MissingServletRequestParameterException.class})
    public ResponseEntity<ErrorPayload> handleMissingServletRequestParameterException(
            MissingServletRequestParameterException exception, WebRequest request) {
        logException(exception, request);

        ErrorPayload errorPayload =
                ErrorPayload.fromException(
                        SUPPRESSED_ERROR_MSG,
                        new InfrastructureException(
                                new ErrorMessage(
                                        MISSING_PARAMETER_MESSAGE,
                                        exception.getParameterName(),
                                        "",
                                        AlertLevel.ERROR)));

        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .contentType(MediaType.APPLICATION_JSON)
                .body(errorPayload);
    }

    @ExceptionHandler({MethodArgumentTypeMismatchException.class})
    public ResponseEntity<ErrorPayload> handleMethodArgumentTypeMismatch(
            MethodArgumentTypeMismatchException exception, WebRequest request) {
        logException(exception, request);

        Class requiredType = exception.getRequiredType();
        String paramType =
                Objects.isNull(requiredType) ? "Unknown Parameter" : requiredType.getName();

        ErrorPayload errorPayload =
                ErrorPayload.fromException(
                        SUPPRESSED_ERROR_MSG,
                        new InfrastructureException(
                                new ErrorMessage(
                                        MISMATCH_PARAMETER_MESSAGE,
                                        exception.getName(),
                                        paramType,
                                        AlertLevel.ERROR)));

        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .contentType(MediaType.APPLICATION_JSON)
                .body(errorPayload);
    }

    @ExceptionHandler({ConstraintViolationException.class})
    public ResponseEntity<ErrorPayload> handleConstraintViolation(
            ConstraintViolationException exception, WebRequest request) {
        logException(exception, request);

        List<ErrorMessage> errorMessages = new ArrayList<>();
        exception
                .getConstraintViolations()
                .forEach(error ->
                        errorMessages.add(
                                new ErrorMessage(
                                        error.getMessage(),
                                        error.getPropertyPath().toString(),
                                        error.getInvalidValue().toString(),
                                        AlertLevel.ERROR)));

        ErrorPayload errorPayload =
                ErrorPayload.fromException(
                        SUPPRESSED_ERROR_MSG, new InfrastructureException(errorMessages));

        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .contentType(MediaType.APPLICATION_JSON)
                .body(errorPayload);
    }

    @ExceptionHandler({MethodArgumentNotValidException.class})
    public ResponseEntity<ErrorPayload> handleMethodArgumentNotValidException(
            MethodArgumentNotValidException exception, WebRequest request) {
        logException(exception);

        List<ErrorMessage> errorMessages = new ArrayList<>();
        exception
                .getFieldErrors()
                .forEach(error ->
                        errorMessages.add(
                                new ErrorMessage(
                                        error.getDefaultMessage(),
                                        error.getField(),
                                        Objects.isNull(error.getRejectedValue())
                                                ? ""
                                                : error.getRejectedValue().toString(),
                                        AlertLevel.ERROR)));

        exception
                .getGlobalErrors()
                .forEach(error ->
                        errorMessages.add(
                                new ErrorMessage(
                                        error.getDefaultMessage(),
                                        error.getObjectName(),
                                        "",
                                        AlertLevel.ERROR)));

        ErrorPayload errorPayload =
                ErrorPayload.fromException(
                        SUPPRESSED_ERROR_MSG, new InfrastructureException(errorMessages));

        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .contentType(MediaType.APPLICATION_JSON)
                .body(errorPayload);
    }

    @ExceptionHandler({NoHandlerFoundException.class})
    public ResponseEntity<ErrorPayload> handleNoHandlerFoundException(
            NoHandlerFoundException exception, WebRequest request) {
        logException(exception);

        ErrorPayload errorPayload =
                ErrorPayload.fromException(
                        SUPPRESSED_ERROR_MSG,
                        new InfrastructureException(
                                new ErrorMessage(
                                        RESOURCE_NOT_FOUND_MSG, "", "", AlertLevel.ERROR)));

        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .contentType(MediaType.APPLICATION_JSON)
                .body(errorPayload);
    }

    @ExceptionHandler({InfrastructureException.class})
    protected ResponseEntity<Object> handleTechnicalErrorException(
            InfrastructureException infrastructureException) {
        logException(infrastructureException);

        if (CollectionUtils.isEmpty(infrastructureException.getErrorMessages())) {
            return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                    .contentType(MediaType.TEXT_PLAIN)
                    .body(infrastructureException.getMessage());
        } else {
            ErrorPayload errorPayload =
                    ErrorPayload.fromException(TECHNICAL_ERROR_MSG, infrastructureException);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(errorPayload);
        }
    }

    @ExceptionHandler({NotFoundException.class})
    protected ResponseEntity<ErrorPayload> handleNotFoundException(NotFoundException exception) {
        logException(exception);
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .contentType(MediaType.APPLICATION_JSON)
                .body(ErrorPayload.fromException(BUSINESS_ERROR_MSG, exception));
    }

    @ExceptionHandler({DomainException.class})
    protected ResponseEntity<Object> handleBusinessErrorException(DomainException domainException) {
        logException(domainException);

        if (CollectionUtils.isEmpty(domainException.getErrorMessages())) {
            return ResponseEntity.badRequest()
                    .contentType(MediaType.TEXT_PLAIN)
                    .body(domainException.getErrorMessages());
        } else {
            ErrorPayload errorPayload =
                    ErrorPayload.fromException(BUSINESS_ERROR_MSG, domainException);
            return ResponseEntity.badRequest()
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(errorPayload);
        }
    }

    @ExceptionHandler({InvalidSearchQueryException.class})
    public ResponseEntity<ErrorPayload> handleInvalidSearchQueryException(
            InvalidSearchQueryException exception) {
        logException(exception);
        ErrorPayload errorPayload = ErrorPayload.fromException(INVALID_SEARCH_MSG, exception);
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .contentType(MediaType.APPLICATION_JSON)
                .body(errorPayload);
    }

    @ExceptionHandler({Exception.class})
    protected ResponseEntity<ErrorPayload> handleUnmanagedException(Exception exception) {
        logException(exception);
        ErrorPayload errorPayload =
                ErrorPayload.singleError(
                        SUPPRESSED_ERROR_MSG,
                        new ErrorMessage(TECHNICAL_ERROR_MSG, AlertLevel.ERROR));

        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .contentType(MediaType.APPLICATION_JSON)
                .body(errorPayload);
    }

    @ExceptionHandler({HttpMessageNotReadableException.class})
    public ResponseEntity<ErrorPayload> handleHttpMessageNotReadableException(
            HttpMessageNotReadableException ex) {
        logException(ex);

        ErrorPayload errorPayload =
                ErrorPayload.singleError(
                        SUPPRESSED_ERROR_MSG, new ErrorMessage(ex.getMessage(), AlertLevel.ERROR));
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .contentType(MediaType.APPLICATION_JSON)
                .body(errorPayload);
    }

    protected void logException(Exception exception, WebRequest webRequest) {
        logException(exception);

        ServletWebRequest servletWebRequest = ((ServletWebRequest) webRequest);
        log.error(
                "Error during requesting {} = {}",
                servletWebRequest.getHttpMethod(),
                servletWebRequest.getRequest().getRequestURI());
    }

    protected void logException(Exception exception) {
        if ((exception instanceof BarkousException)) {
            log.error("{}: {}", exception.getClass().getSimpleName(), exception.getMessage());
            logExtendedBarkousException((BarkousException) exception);
        } else {
            log.error("[GENERIC ERROR] An error occurred", exception);
        }
    }

    protected void logExtendedBarkousException(BarkousException barkousException) {
        if (!CollectionUtils.isEmpty(barkousException.getErrorMessages())) {
            log.error("An error occurred, Error Message = {}", barkousException.getErrorMessages());
        }
    }
}
