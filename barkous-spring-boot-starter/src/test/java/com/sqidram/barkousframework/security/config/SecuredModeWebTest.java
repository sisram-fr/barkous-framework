// Copyright (c) 2025-2026 sqidram. Licensed under the Apache License, Version 2.0 (see LICENSE).
package com.sqidram.barkousframework.security.config;

import static com.sqidram.barkousframework.security.test.Jwts.jwt;
import static org.hamcrest.Matchers.startsWith;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.sqidram.barkousframework.security.test.SecurityTestApplication;
import com.sqidram.barkousframework.security.web.ErrorPayloadAccessDeniedHandler;
import com.sqidram.barkousframework.security.web.ErrorPayloadAuthenticationEntryPoint;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpHeaders;
import org.springframework.security.oauth2.jwt.BadJwtException;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

/** Default mode: every non-public request needs a JWT verified by the JwtDecoder. */
@SpringBootTest(
        classes = SecurityTestApplication.class,
        properties = {
            "barkous.security.enabled=true",
            "barkous.security.public-paths=/public/**",
            "barkous.security.identity-provider.type=keycloak",
            "barkous.security.identity-provider.client-id=student-api"
        })
@AutoConfigureMockMvc
class SecuredModeWebTest {

    @Autowired private MockMvc mockMvc;

    @MockitoBean private JwtDecoder jwtDecoder;

    private void givenToken(String value, List<String> realmRoles, List<String> clientRoles) {
        when(jwtDecoder.decode(value))
                .thenReturn(
                        jwt(
                                Map.of(
                                        "sub",
                                        "id-1",
                                        "preferred_username",
                                        "alice",
                                        "realm_access",
                                        Map.of("roles", realmRoles),
                                        "resource_access",
                                        Map.of("student-api", Map.of("roles", clientRoles)))));
    }

    @Test
    void publicPathIsReachableWithoutToken() throws Exception {
        mockMvc.perform(get("/public/ping"))
                .andExpect(status().isOk())
                .andExpect(content().string("pong"));
    }

    /** Spring Security 7 points clients to this metadata (RFC 9728) in WWW-Authenticate. */
    @Test
    void protectedResourceMetadataIsPublic() throws Exception {
        mockMvc.perform(get("/.well-known/oauth-protected-resource"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.resource").exists());
    }

    @Test
    void requestWithoutTokenGets401WithErrorPayload() throws Exception {
        mockMvc.perform(get("/protected/me"))
                .andExpect(status().isUnauthorized())
                .andExpect(header().string(HttpHeaders.WWW_AUTHENTICATE, startsWith("Bearer")))
                .andExpect(
                        jsonPath("$.message").value(ErrorPayloadAuthenticationEntryPoint.MESSAGE))
                .andExpect(jsonPath("$.correlationId").exists());
    }

    @Test
    void tokenRejectedByTheDecoderGets401() throws Exception {
        when(jwtDecoder.decode("forged")).thenThrow(new BadJwtException("Invalid signature"));

        mockMvc.perform(get("/protected/me").header(HttpHeaders.AUTHORIZATION, "Bearer forged"))
                .andExpect(status().isUnauthorized())
                .andExpect(
                        jsonPath("$.message").value(ErrorPayloadAuthenticationEntryPoint.MESSAGE));
    }

    @Test
    void validTokenExposesTheAuthenticatedUser() throws Exception {
        givenToken("good", List.of("USER"), List.of());

        mockMvc.perform(get("/protected/me").header(HttpHeaders.AUTHORIZATION, "Bearer good"))
                .andExpect(status().isOk())
                .andExpect(content().string("alice"));
    }

    @Test
    void missingRoleGets403WithErrorPayload() throws Exception {
        givenToken("user", List.of("USER"), List.of());

        mockMvc.perform(get("/protected/admin").header(HttpHeaders.AUTHORIZATION, "Bearer user"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.message").value(ErrorPayloadAccessDeniedHandler.MESSAGE));
    }

    @Test
    void realmRoleGrantsAccess() throws Exception {
        givenToken("admin", List.of("ADMIN"), List.of());

        mockMvc.perform(get("/protected/admin").header(HttpHeaders.AUTHORIZATION, "Bearer admin"))
                .andExpect(status().isOk());
    }

    @Test
    void clientRoleOfThisApiGrantsAccess() throws Exception {
        givenToken("client-admin", List.of("USER"), List.of("ADMIN"));

        mockMvc.perform(
                        get("/protected/admin")
                                .header(HttpHeaders.AUTHORIZATION, "Bearer client-admin"))
                .andExpect(status().isOk());
    }
}
