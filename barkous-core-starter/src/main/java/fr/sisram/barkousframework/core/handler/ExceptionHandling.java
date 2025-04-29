package fr.sisram.barkousframework.core.handler;

import fr.sisram.barkousframework.exceptions.contract.BarkousException;
import fr.sisram.barkousframework.exceptions.contract.DomainException;
import fr.sisram.barkousframework.exceptions.contract.InfrastructureException;
import fr.sisram.barkousframework.exceptions.contract.errorpayload.AlertLevel;
import fr.sisram.barkousframework.exceptions.contract.errorpayload.ErrorMessage;
import fr.sisram.barkousframework.exceptions.contract.errorpayload.ErrorPayload;
import jakarta.validation.ConstraintViolationException;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.dao.DataIntegrityViolationException;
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

@Slf4j
@RestControllerAdvice
public class ExceptionHandling {
    public static final String SUPPRESSED_ERROR_MSG =
            "An internal error occurred. Please contact your administrator for more information. If"
                    + " the problem persists, please contact the support team.";
    public static final String TECHNICAL_ERROR_MSG =
            "A technical error occurred. Please contact your administrator for more information. If"
                    + " the problem persists, please contact the support team. Technical details:";
    public static final String BUSINESS_ERROR_MSG =
            "A business error occurred. Please contact your administrator for more information.";
    public static final String RESOURCE_NOT_FOUND_MSG = "The resource was not found";
    public static final String DATA_INTEGRITY_VIOLATION_LABEL =
            "Data Integrity Violation Exception";
    public static final String DATA_INTEGRITY_VIOLATION_MSG = "A constraint has been violated.";
    public static final String UK_PREFIX = "uk_";
    public static final String FK_PREFIX = "fk_";
    public static final String UK_ERROR_MSG = "A unique key constraint has been violated";
    public static final String FK_ERROR_MSG = "A foreign key constraint has been violated";
    public static final String MISSING_PARAMETER_MESSAGE = "Missing parameter";
    public static final String MISMATCH_PARAMETER_MESSAGE = "Mismatch parameter";

    // BAD REQUEST ERRORS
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
                                        StringUtils.EMPTY,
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
                .forEach(
                        error ->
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
                .forEach(
                        error ->
                                errorMessages.add(
                                        new ErrorMessage(
                                                error.getDefaultMessage(),
                                                error.getField(),
                                                Objects.isNull(error.getRejectedValue())
                                                        ? StringUtils.EMPTY
                                                        : error.getRejectedValue().toString(),
                                                AlertLevel.ERROR)));

        exception
                .getGlobalErrors()
                .forEach(
                        error ->
                                errorMessages.add(
                                        new ErrorMessage(
                                                error.getDefaultMessage(),
                                                error.getObjectName(),
                                                StringUtils.EMPTY,
                                                AlertLevel.ERROR)));

        ErrorPayload errorPayload =
                ErrorPayload.fromException(
                        SUPPRESSED_ERROR_MSG, new InfrastructureException(errorMessages));

        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .contentType(MediaType.APPLICATION_JSON)
                .body(errorPayload);
    }

    @ExceptionHandler({DataIntegrityViolationException.class})
    public ResponseEntity<ErrorPayload> handleDataIntegrityViolationException(
            DataIntegrityViolationException exception, WebRequest request) {
        logException(exception);
        String formattedMessage = prepareConstraintViolationMessage(exception);

        ErrorPayload errorPayload =
                ErrorPayload.fromException(
                        SUPPRESSED_ERROR_MSG,
                        new InfrastructureException(
                                new ErrorMessage(
                                        DATA_INTEGRITY_VIOLATION_LABEL,
                                        formattedMessage,
                                        StringUtils.EMPTY,
                                        AlertLevel.ERROR)));

        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .contentType(MediaType.APPLICATION_JSON)
                .body(errorPayload);
    }

    private String prepareConstraintViolationMessage(DataIntegrityViolationException exception) {
        String message = DATA_INTEGRITY_VIOLATION_MSG;
        Pattern constraintPattern = Pattern.compile("[fu]k_\\w+");
        Matcher m = constraintPattern.matcher(exception.getMessage());
        if (m.find()) {
            String constraintName = m.group(0);
            if (constraintName.startsWith(UK_PREFIX)) {
                message = UK_ERROR_MSG;
            } else if (constraintName.contains(FK_PREFIX)) {
                message = FK_ERROR_MSG;
            }
        }
        return message;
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
                                        RESOURCE_NOT_FOUND_MSG,
                                        StringUtils.EMPTY,
                                        StringUtils.EMPTY,
                                        AlertLevel.ERROR)));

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

    // INTERNAL SERVER ERRORS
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

    // UTILS METHODS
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
            log.error("A {} occurred", exception.getMessage());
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
