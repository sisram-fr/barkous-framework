// Copyright (c) 2025-2026 sqidram. Licensed under the Apache License, Version 2.0 (see LICENSE).
package com.sqidram.example.directory;

import static org.awaitility.Awaitility.await;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import com.sqidram.example.SearchEngine;
import com.sqidram.example.StudentApplication;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.context.ImportTestcontainers;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.RequestPostProcessor;

/**
 * The directory end to end: students enrolled in the database are copied to Elasticsearch by the
 * events of the student module, then searched there.
 */
@SpringBootTest(
        classes = StudentApplication.class,
        properties = {
            "spring.datasource.url=jdbc:h2:mem:directory;DB_CLOSE_DELAY=-1",
            "spring.jpa.hibernate.ddl-auto=create-drop"
        })
@AutoConfigureMockMvc
@ImportTestcontainers(SearchEngine.class)
@DirtiesContext
class DirectoryApiTest {

    private static final String STUDENTS = "/api/v1/students";
    private static final String DIRECTORY = "/api/v1/directory";

    /** The index is shared with the other API tests: each name of this class is unique. */
    private final String run = UUID.randomUUID().toString().substring(0, 8);

    @Autowired private MockMvc mockMvc;

    @MockitoBean private JwtDecoder jwtDecoder;

    private static RequestPostProcessor admin() {
        return jwt().jwt(token -> token.subject("alice"))
                .authorities(new SimpleGrantedAuthority("ROLE_STUDENT_ADMIN"));
    }

    private static RequestPostProcessor reader() {
        return jwt().authorities(new SimpleGrantedAuthority("ROLE_STUDENT_READER"));
    }

    private String enroll(String name, String email) throws Exception {
        String body =
                mockMvc.perform(
                                post(STUDENTS)
                                        .with(admin())
                                        .contentType(MediaType.APPLICATION_JSON)
                                        .content(
                                                "{\"name\":\""
                                                        + name
                                                        + "\",\"email\":\""
                                                        + email
                                                        + "\"}"))
                        .andExpect(status().isCreated())
                        .andReturn()
                        .getResponse()
                        .getContentAsString();
        return JsonPath.read(body, "$.id");
    }

    private List<String> namesFound(String filter) throws Exception {
        String body =
                mockMvc.perform(get(DIRECTORY).with(reader()).param("q", filter))
                        .andExpect(status().isOk())
                        .andReturn()
                        .getResponse()
                        .getContentAsString();
        return JsonPath.read(body, "$.content[*].name");
    }

    @Test
    void anEnrolledStudentIsCopiedToTheDirectory() throws Exception {
        String id = enroll("Ada " + run, "ada." + run + "@example.org");

        await().until(() -> namesFound("name:eq:Ada " + run).equals(List.of("Ada " + run)));
        mockMvc.perform(get(DIRECTORY).with(reader()).param("q", "email:startWith:ada." + run))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].id").value(id))
                .andExpect(jsonPath("$.content[0].enrolledOn").isNotEmpty())
                .andExpect(jsonPath("$.page.totalElements").value(1));
    }

    @Test
    void aRenamedStudentIsRenamedInTheDirectory() throws Exception {
        String id = enroll("Grace " + run, "grace." + run + "@example.org");
        await().until(() -> !namesFound("name:eq:Grace " + run).isEmpty());

        mockMvc.perform(
                        put(STUDENTS + "/" + id + "/name")
                                .with(admin())
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("{\"name\":\"Grace Hopper " + run + "\"}"))
                .andExpect(status().isNoContent());

        await().until(() ->
                namesFound("email:eq:grace." + run + "@example.org")
                        .equals(List.of("Grace Hopper " + run)));
    }

    @Test
    void theDirectoryHasItsOwnSearchContract() throws Exception {
        mockMvc.perform(get(DIRECTORY).with(reader()).param("q", "email:contains:example"))
                .andExpect(status().isBadRequest());
        // Never read as an empty query, which would return every card
        mockMvc.perform(get(DIRECTORY).with(reader()).param("q", "name"))
                .andExpect(status().isBadRequest());
        mockMvc.perform(get(DIRECTORY + "/search-fields").with(reader()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("name"))
                .andExpect(jsonPath("$[1].operators[1]").value("startWith"))
                .andExpect(jsonPath("$[2].type").value("LocalDate"));
    }

    @Test
    void readingNeedsAToken() throws Exception {
        mockMvc.perform(get(DIRECTORY)).andExpect(status().isUnauthorized());
    }
}
