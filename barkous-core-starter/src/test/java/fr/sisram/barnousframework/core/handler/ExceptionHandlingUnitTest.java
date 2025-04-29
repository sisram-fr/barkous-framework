package fr.sisram.barkousframework.core.handler;

import static fr.sisram.barkousframework.core.handler.ExceptionHandling.RESOURCE_NOT_FOUND_MSG;
import static fr.sisram.barkousframework.core.handler.ExceptionHandling.SUPPRESSED_ERROR_MSG;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import fr.sisram.barkousframework.exceptions.contract.DomainException;
import fr.sisram.barkousframework.exceptions.contract.InfrastructureException;
import fr.sisram.barkousframework.exceptions.contract.errorpayload.AlertLevel;
import fr.sisram.barkousframework.exceptions.contract.errorpayload.ErrorMessage;
import fr.sisram.barkousframework.exceptions.contract.errorpayload.ErrorPayload;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Path;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.context.request.ServletWebRequest;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.NoHandlerFoundException;

class ExceptionHandlingUnitTest {

    private ExceptionHandling exceptionHandling;

    @BeforeEach
    void setUp() {
        exceptionHandling = new ExceptionHandling();
    }

    @Test
    void handleMissingServletRequestParameterException_shouldReturnBadRequest() {
        MissingServletRequestParameterException exception =
                new MissingServletRequestParameterException("paramName", "String");
        WebRequest request = new ServletWebRequest(new MockHttpServletRequest());

        ResponseEntity<ErrorPayload> response =
                exceptionHandling.handleMissingServletRequestParameterException(exception, request);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(SUPPRESSED_ERROR_MSG, response.getBody().getMessage());
        assertEquals("paramName", response.getBody().getErrors().get(0).getField());
    }

    @Test
    void handleMethodArgumentTypeMismatch_shouldReturnBadRequest() {
        MethodArgumentTypeMismatchException exception =
                mock(MethodArgumentTypeMismatchException.class);
        doReturn(String.class).when(exception).getRequiredType();
        doReturn("paramName").when(exception).getName();

        WebRequest request = new ServletWebRequest(new MockHttpServletRequest());

        ResponseEntity<ErrorPayload> response =
                exceptionHandling.handleMethodArgumentTypeMismatch(exception, request);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(SUPPRESSED_ERROR_MSG, response.getBody().getMessage());
        assertEquals("paramName", response.getBody().getErrors().get(0).getField());
        assertEquals("java.lang.String", response.getBody().getErrors().get(0).getValue());
    }

    @Test
    void handleConstraintViolation_shouldReturnBadRequest() {
        ConstraintViolation<?> violation = mock(ConstraintViolation.class);
        Path path = mock(Path.class);
        when(path.toString()).thenReturn("fieldName");
        when(violation.getPropertyPath()).thenReturn(path);
        when(violation.getInvalidValue()).thenReturn("invalidValue");
        when(violation.getMessage()).thenReturn("Invalid value");
        Set<ConstraintViolation<?>> violations = Collections.singleton(violation);
        ConstraintViolationException exception = new ConstraintViolationException(violations);
        WebRequest request = new ServletWebRequest(new MockHttpServletRequest());

        ResponseEntity<ErrorPayload> response =
                exceptionHandling.handleConstraintViolation(exception, request);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNotNull(response.getBody().getMessage());
        assertEquals("fieldName", response.getBody().getErrors().get(0).getField());
        assertEquals("invalidValue", response.getBody().getErrors().get(0).getValue());
    }

    @Test
    void handleMethodArgumentNotValidException_shouldReturnBadRequest() {
        MethodArgumentNotValidException exception = mock(MethodArgumentNotValidException.class);
        when(exception.getFieldErrors())
                .thenReturn(
                        List.of(
                                new org.springframework.validation.FieldError(
                                        "objectName", "fieldName", "defaultMessage")));
        when(exception.getGlobalErrors())
                .thenReturn(
                        List.of(
                                new org.springframework.validation.ObjectError(
                                        "objectName", "defaultMessage")));
        WebRequest request = new ServletWebRequest(new MockHttpServletRequest());

        ResponseEntity<ErrorPayload> response =
                exceptionHandling.handleMethodArgumentNotValidException(exception, request);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(SUPPRESSED_ERROR_MSG, response.getBody().getMessage());

        assertEquals("fieldName", response.getBody().getErrors().get(0).getField());
        assertEquals("defaultMessage", response.getBody().getErrors().get(0).getMessage());
        assertEquals("objectName", response.getBody().getErrors().get(1).getField());
        assertEquals("defaultMessage", response.getBody().getErrors().get(1).getMessage());
    }

    @Test
    void handleDataIntegrityViolationException_shouldReturnBadRequest() {
        DataIntegrityViolationException exception = new DataIntegrityViolationException("uk_test");
        WebRequest request = new ServletWebRequest(new MockHttpServletRequest());

        ResponseEntity<ErrorPayload> response =
                exceptionHandling.handleDataIntegrityViolationException(exception, request);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(SUPPRESSED_ERROR_MSG, response.getBody().getMessage());

        assertEquals(
                "A unique key constraint has been violated",
                response.getBody().getErrors().get(0).getField());
        assertEquals(
                "Data Integrity Violation Exception",
                response.getBody().getErrors().get(0).getMessage());
    }

    @Test
    void handleNoHandlerFoundException_shouldReturnNotFound() {
        NoHandlerFoundException exception = new NoHandlerFoundException("GET", "/test", null);
        WebRequest request = new ServletWebRequest(new MockHttpServletRequest());

        ResponseEntity<ErrorPayload> response =
                exceptionHandling.handleNoHandlerFoundException(exception, request);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(RESOURCE_NOT_FOUND_MSG, response.getBody().getErrors().get(0).getMessage());
    }

    @Test
    void handleTechnicalErrorException_withErrorMessages_shouldReturnInternalServerError() {
        InfrastructureException exception =
                new InfrastructureException(
                        new ErrorMessage("Technical error", "field", "message", AlertLevel.ERROR));

        ResponseEntity<Object> response =
                exceptionHandling.handleTechnicalErrorException(exception);

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(
                "Technical error",
                ((ErrorPayload) response.getBody()).getErrors().get(0).getMessage());
        assertEquals("message", ((ErrorPayload) response.getBody()).getErrors().get(0).getValue());
        assertEquals("field", ((ErrorPayload) response.getBody()).getErrors().get(0).getField());
    }

    @Test
    void handleTechnicalErrorException_withoutErrorMessages_shouldReturnServiceUnavailable() {
        InfrastructureException exception =
                new InfrastructureException("Technical error", AlertLevel.ERROR);

        ResponseEntity<Object> response =
                exceptionHandling.handleTechnicalErrorException(exception);

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(
                "Technical error",
                ((ErrorPayload) response.getBody()).getErrors().get(0).getMessage());
    }

    @Test
    void handleBusinessErrorException_withoutErrorMessages_shouldReturnBadRequest() {
        DomainException exception = new DomainException("Business error", AlertLevel.ERROR);

        ResponseEntity<Object> response = exceptionHandling.handleBusinessErrorException(exception);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNotNull(response.getBody());
        assertTrue(((ErrorPayload) response.getBody()).getErrors() instanceof List);
    }

    @Test
    void handleUnmanagedException_shouldReturnInternalServerError() {
        Exception exception = new RuntimeException("Unmanaged error");

        ResponseEntity<ErrorPayload> response =
                exceptionHandling.handleUnmanagedException(exception);

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(SUPPRESSED_ERROR_MSG, response.getBody().getMessage());
    }

    @Test
    void handleHttpMessageNotReadableException_shouldReturnInternalServerError() {
        HttpMessageNotReadableException exception =
                new HttpMessageNotReadableException("Unreadable message");

        ResponseEntity<ErrorPayload> response =
                exceptionHandling.handleHttpMessageNotReadableException(exception);

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("Unreadable message", response.getBody().getErrors().get(0).getMessage());
    }
}
