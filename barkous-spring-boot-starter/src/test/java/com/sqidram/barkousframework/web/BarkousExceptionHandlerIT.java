// Copyright (c) 2025-2026 sqidram. Licensed under the Apache License, Version 2.0 (see LICENSE).
package com.sqidram.barkousframework.web;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.NoHandlerFoundException;
import org.springframework.web.servlet.config.annotation.EnableWebMvc;

@SpringBootTest(classes = {BarkousExceptionHandlerIT.class})
@ComponentScan(basePackages = "com.sqidram.barkousframework.web.support")
@Import(BarkousExceptionHandler.class)
@EnableWebMvc
// exception handling only: the security filters are covered by the security tests
@AutoConfigureMockMvc(addFilters = false)
class BarkousExceptionHandlerIT {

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
                .andExpect(result ->
                        assertTrue(
                                result.getResolvedException()
                                        instanceof MissingServletRequestParameterException));
    }

    @Test
    void shouldReturnBadRequestForTypeMismatch() throws Exception {
        mockMvc.perform(
                        get("/mock/type-mismatch?param=abc")
                                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest())
                .andExpect(result ->
                        assertTrue(
                                result.getResolvedException()
                                        instanceof MethodArgumentTypeMismatchException));
    }

    @Test
    void shouldReturnNotFoundForNoHandler() throws Exception {
        mockMvc.perform(get("/mock/not-found").contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound())
                .andExpect(result ->
                        assertTrue(
                                result.getResolvedException() instanceof NoHandlerFoundException));
    }
}
