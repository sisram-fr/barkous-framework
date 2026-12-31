// Copyright (c) 2025-2026 sqidram. Licensed under the Apache License, Version 2.0 (see LICENSE).
package com.sqidram.barkousframework.web;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.jupiter.api.Assertions.*;

import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.read.ListAppender;
import com.sqidram.barkousframework.kernel.error.AlertLevel;
import com.sqidram.barkousframework.kernel.error.BarkousException;
import com.sqidram.barkousframework.kernel.error.DomainException;
import com.sqidram.barkousframework.kernel.error.ErrorMessage;
import com.sqidram.barkousframework.kernel.error.InfrastructureException;
import java.util.List;
import org.hamcrest.CoreMatchers;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.slf4j.LoggerFactory;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.web.context.request.ServletWebRequest;
import org.springframework.web.context.request.WebRequest;

public class BarkousExceptionHandlerLoggingTest {

    private BarkousExceptionHandler exceptionHandling;
    private ListAppender<ILoggingEvent> listAppender;

    @BeforeEach
    void setUp() {
        exceptionHandling = new BarkousExceptionHandler();
        // Setup Logback appender for testing
        Logger logger = (Logger) LoggerFactory.getLogger(BarkousExceptionHandler.class);
        listAppender = new ListAppender<>();
        listAppender.start();
        logger.addAppender(listAppender);
    }

    @Test
    void logException_withWebRequest_shouldLogCorrectly() {
        // Given
        Exception exception = new RuntimeException("Test exception");
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/test");
        WebRequest webRequest = new ServletWebRequest(request);

        // When
        exceptionHandling.logException(exception, webRequest);

        // Then
        List<ILoggingEvent> logsList = listAppender.list;
        assertEquals(2, logsList.size());
        assertEquals(Level.ERROR, logsList.get(0).getLevel());
        assertThat(
                logsList.get(0).getFormattedMessage(),
                CoreMatchers.containsString("[GENERIC ERROR] An error occurred"));
        assertEquals(Level.ERROR, logsList.get(1).getLevel());
        assertEquals("Error during requesting GET = /test", logsList.get(1).getFormattedMessage());
    }

    @Test
    void logException_withTechnicalErrorException_shouldLogCorrectly() {
        // Given
        InfrastructureException exception =
                new InfrastructureException("Technical error", AlertLevel.ERROR);

        // When
        exceptionHandling.logException(exception);

        // Then
        List<ILoggingEvent> logsList = listAppender.list;
        assertEquals(Level.ERROR, logsList.get(0).getLevel());
        assertThat(
                logsList.get(0).getFormattedMessage(),
                CoreMatchers.containsString("InfrastructureException: "));
    }

    @Test
    void logException_withBusinessErrorException_shouldLogCorrectly() {
        // Given
        DomainException exception = new DomainException("Business error", AlertLevel.ERROR);

        // When
        exceptionHandling.logException(exception);

        // Then
        List<ILoggingEvent> logsList = listAppender.list;
        assertEquals(Level.ERROR, logsList.get(0).getLevel());
        assertThat(
                logsList.get(0).getFormattedMessage(),
                CoreMatchers.containsString("DomainException: Business error"));
    }

    @Test
    void logException_withGenericException_shouldLogCorrectly() {
        // Given
        Exception exception = new RuntimeException("Generic error");

        // When
        exceptionHandling.logException(exception);

        // Then
        List<ILoggingEvent> logsList = listAppender.list;
        assertEquals(1, logsList.size());
        assertEquals(Level.ERROR, logsList.get(0).getLevel());
        assertThat(
                logsList.get(0).getFormattedMessage(),
                CoreMatchers.containsString("[GENERIC ERROR] An error occurred"));
    }

    @Test
    void logExtendedBarkousException_withErrorMessages_shouldLogCorrectly() {
        // Given
        BarkousException exception =
                new InfrastructureException(
                        List.of(new ErrorMessage("message", "field", "value", AlertLevel.ERROR)));

        // When
        exceptionHandling.logExtendedBarkousException(exception);

        // Then
        List<ILoggingEvent> logsList = listAppender.list;
        assertEquals(Level.ERROR, logsList.get(0).getLevel());
        assertEquals(
                "An error occurred, Error Message = [ErrorMessage(message=message, field=field,"
                        + " value=value, alertLevel=ERROR)]",
                logsList.get(0).getFormattedMessage());
    }
}
