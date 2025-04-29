package fr.sisram.barkousframework.security.exception;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.read.ListAppender;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.slf4j.LoggerFactory;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

class BarkousAuthenticationFailureHandlerTest {

    private BarkousAuthenticationFailureHandler handler;
    private ListAppender<ILoggingEvent> listAppender;

    @BeforeEach
    void setUp() {
        handler = new BarkousAuthenticationFailureHandler();

        // Setup Logback appender for testing
        Logger logger = (Logger) LoggerFactory.getLogger(BarkousAuthenticationFailureHandler.class);
        listAppender = new ListAppender<>();
        listAppender.start();
        logger.addAppender(listAppender);
    }

    @Test
    void onAuthenticationFailure_withDebugEnabled_shouldLogErrorMessage() {
        // Given
        Logger logger = (Logger) LoggerFactory.getLogger(BarkousAuthenticationFailureHandler.class);
        logger.setLevel(Level.DEBUG);
        HttpServletRequest request = new MockHttpServletRequest();
        HttpServletResponse response = new MockHttpServletResponse();
        AuthenticationException exception = new UsernameNotFoundException("User not found");

        // When
        handler.onAuthenticationFailure(request, response, exception);

        // Then
        assertEquals(1, listAppender.list.size());
        assertEquals(Level.ERROR, listAppender.list.get(0).getLevel());
        assertEquals(
                "Authentication Error, error message : UsernameNotFoundException: User not found",
                listAppender.list.get(0).getFormattedMessage());
    }

    @Test
    void onAuthenticationFailure_withDebugDisabled_shouldNotLogErrorMessage() {
        // Given
        Logger logger = (Logger) LoggerFactory.getLogger(BarkousAuthenticationFailureHandler.class);
        logger.setLevel(Level.INFO);
        HttpServletRequest request = new MockHttpServletRequest();
        HttpServletResponse response = new MockHttpServletResponse();
        AuthenticationException exception = new UsernameNotFoundException("User not found");

        // When
        handler.onAuthenticationFailure(request, response, exception);

        // Then
        assertTrue(listAppender.list.isEmpty());
    }

    @Test
    void onAuthenticationFailure_shouldSetResponseStatusToUnauthorized() {
        // Given
        HttpServletRequest request = new MockHttpServletRequest();
        HttpServletResponse response = new MockHttpServletResponse();
        AuthenticationException exception = new UsernameNotFoundException("User not found");

        // When
        handler.onAuthenticationFailure(request, response, exception);

        // Then
        assertEquals(401, response.getStatus());
    }

    @Test
    void onAuthenticationFailure_shouldSetContentTypeToJson() {
        // Given
        HttpServletRequest request = new MockHttpServletRequest();
        HttpServletResponse response = new MockHttpServletResponse();
        AuthenticationException exception = new UsernameNotFoundException("User not found");

        // When
        handler.onAuthenticationFailure(request, response, exception);

        // Then
        assertEquals("application/json;charset=UTF-8", response.getContentType());
    }

    @Test
    void onAuthenticationFailure_shouldSetCharacterEncodingToUtf8() {
        // Given
        HttpServletRequest request = new MockHttpServletRequest();
        HttpServletResponse response = new MockHttpServletResponse();
        AuthenticationException exception = new UsernameNotFoundException("User not found");

        // When
        handler.onAuthenticationFailure(request, response, exception);

        // Then
        assertEquals("UTF-8", response.getCharacterEncoding());
    }
}
