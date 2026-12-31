// Copyright (c) 2025-2026 sqidram. Licensed under the Apache License, Version 2.0 (see LICENSE).
package com.sqidram.barkousframework.security.config;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.sqidram.barkousframework.security.test.SecurityTestApplication;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

/** Development mode: no token needed, every request runs as the configured dev user. */
@SpringBootTest(
        classes = SecurityTestApplication.class,
        properties = {
            "barkous.security.enabled=false",
            "barkous.security.dev-user.username=jane",
            "barkous.security.dev-user.authorities=ROLE_ADMIN"
        })
@ActiveProfiles("local")
@AutoConfigureMockMvc
class UnsecuredModeWebTest {

    @Autowired private MockMvc mockMvc;

    @Test
    void requestRunsAsTheConfiguredDevUser() throws Exception {
        mockMvc.perform(get("/protected/me"))
                .andExpect(status().isOk())
                .andExpect(content().string("jane"));
    }

    @Test
    void devUserAuthoritiesApply() throws Exception {
        mockMvc.perform(get("/protected/admin")).andExpect(status().isOk());
    }
}
