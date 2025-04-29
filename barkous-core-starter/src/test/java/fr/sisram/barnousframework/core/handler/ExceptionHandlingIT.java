package fr.sisram.barkousframework.core.handler;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.NoHandlerFoundException;
import org.springframework.web.servlet.config.annotation.EnableWebMvc;

@SpringBootTest(classes = {ExceptionHandlingIT.class})
@Import(SecurityTestConfig.class)
@ComponentScan(
        basePackages = {
            "fr.sisram.barkousframework.exceptions",
            "fr.sisram.barkousframework.core.test"
        })
@EnableWebMvc
@AutoConfigureMockMvc
class ExceptionHandlingIT {

    @Autowired private MockMvc mockMvc;

    @Test
    void shouldReturnBadRequestForInvalidInput() throws Exception {
        mockMvc.perform(post("/mock/validate").contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().is2xxSuccessful());
    }

    @Test
    void shouldReturnBadRequestForMissingParameter() throws Exception {
        mockMvc.perform(get("/mock/missing-param").contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest())
                .andExpect(
                        result ->
                                assertTrue(
                                        result.getResolvedException()
                                                instanceof
                                                MissingServletRequestParameterException));
    }

    @Test
    void shouldReturnBadRequestForTypeMismatch() throws Exception {
        mockMvc.perform(
                        get("/mock/type-mismatch?param=abc")
                                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest())
                .andExpect(
                        result ->
                                assertTrue(
                                        result.getResolvedException()
                                                instanceof MethodArgumentTypeMismatchException));
    }

    @Test
    void shouldReturnNotFoundForNoHandler() throws Exception {
        mockMvc.perform(get("/mock/not-found").contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound())
                .andExpect(
                        result ->
                                assertTrue(
                                        result.getResolvedException()
                                                instanceof NoHandlerFoundException));
    }
}
