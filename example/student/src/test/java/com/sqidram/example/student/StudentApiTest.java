// Copyright (c) 2025-2026 sqidram. Licensed under the Apache License, Version 2.0 (see LICENSE).
package com.sqidram.example.student;

import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.startsWith;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import com.sqidram.example.SearchEngine;
import com.sqidram.example.StudentApplication;
import com.sqidram.example.student.domain.event.StudentEnrolledEvent;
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
import org.springframework.test.context.event.ApplicationEvents;
import org.springframework.test.context.event.RecordApplicationEvents;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.RequestPostProcessor;

/** The students API end to end, on H2, with the Barkous security on. */
@SpringBootTest(
        classes = StudentApplication.class,
        properties = {
            "spring.datasource.url=jdbc:h2:mem:students;DB_CLOSE_DELAY=-1",
            "spring.jpa.hibernate.ddl-auto=create-drop",
            "barkous.search.max-page-size=10"
        })
@AutoConfigureMockMvc
@RecordApplicationEvents
@ImportTestcontainers(SearchEngine.class)
@DirtiesContext
class StudentApiTest {

    private static final String STUDENTS = "/api/v1/students";

    @Autowired private MockMvc mockMvc;
    @Autowired private ApplicationEvents events;

    /** Tokens are built by the tests; no identity provider is called. */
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

    @Test
    void enrollingAStudentPublishesStudentEnrolled() throws Exception {
        String id = enroll("Ada Lovelace", "ada@example.org");

        mockMvc.perform(get(STUDENTS + "/" + id).with(reader()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Ada Lovelace"))
                .andExpect(jsonPath("$.email").value("ada@example.org"))
                .andExpect(jsonPath("$.enrolledOn").isNotEmpty());
        org.assertj.core.api.Assertions.assertThat(events.stream(StudentEnrolledEvent.class))
                .extracting(e -> e.studentId().value().toString(), StudentEnrolledEvent::enrolledBy)
                .containsExactly(org.assertj.core.groups.Tuple.tuple(id, "alice"));
    }

    @Test
    void theLocationOfANewStudentIsReturned() throws Exception {
        mockMvc.perform(
                        post(STUDENTS)
                                .with(admin())
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("{\"name\":\"Grace\",\"email\":\"grace@example.org\"}"))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", startsWith(STUDENTS + "/")));
    }

    @Test
    void anEmailCanOnlyBeUsedOnce() throws Exception {
        enroll("Alan", "alan@example.org");

        mockMvc.perform(
                        post(STUDENTS)
                                .with(admin())
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("{\"name\":\"Alan bis\",\"email\":\"ALAN@example.org\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(
                        jsonPath("$.errors[0].message")
                                .value("A student is already enrolled with this email"));
    }

    @Test
    void anInvalidBodyIsRefused() throws Exception {
        mockMvc.perform(
                        post(STUDENTS)
                                .with(admin())
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("{\"name\":\"\",\"email\":\"nope\"}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void writingNeedsTheAdminRoleAndReadingAToken() throws Exception {
        mockMvc.perform(
                        post(STUDENTS)
                                .with(reader())
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("{\"name\":\"Eve\",\"email\":\"eve@example.org\"}"))
                .andExpect(status().isForbidden());
        mockMvc.perform(get(STUDENTS)).andExpect(status().isUnauthorized());
    }

    @Test
    void anUnknownStudentIsNotFound() throws Exception {
        mockMvc.perform(get(STUDENTS + "/" + UUID.randomUUID()).with(reader()))
                .andExpect(status().isNotFound());
    }

    @Test
    void renamingAStudent() throws Exception {
        String id = enroll("Barbara", "barbara@example.org");

        mockMvc.perform(
                        put(STUDENTS + "/" + id + "/name")
                                .with(admin())
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("{\"name\":\"Barbara Liskov\"}"))
                .andExpect(status().isNoContent());
        mockMvc.perform(get(STUDENTS + "/" + id).with(reader()))
                .andExpect(jsonPath("$.name").value("Barbara Liskov"));
    }

    @Test
    void searchingWithTheBarkousPagingContract() throws Exception {
        enroll("Zoe Search", "zoe.search@example.org");
        enroll("Zack Search", "zack.search@example.org");

        mockMvc.perform(
                        get(STUDENTS)
                                .param("q", "name:endWith:Search")
                                .param("sort", "name,desc")
                                .param("size", "500")
                                .with(reader()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[*].name", contains("Zoe Search", "Zack Search")))
                .andExpect(jsonPath("$.page.size").value(10))
                .andExpect(jsonPath("$.page.totalElements").value(2))
                .andExpect(jsonPath("$.sort[0].direction").value("DESC"));
    }

    @Test
    void onlyTheQueryableFieldsCanBeSearchedAndSorted() throws Exception {
        mockMvc.perform(get(STUDENTS).param("sort", "email").with(reader()))
                .andExpect(status().isBadRequest());
        mockMvc.perform(get(STUDENTS).param("q", "enrolledOn:eq:2026-01-01").with(reader()))
                .andExpect(status().isBadRequest());
        mockMvc.perform(get(STUDENTS).param("q", "email:contains:example").with(reader()))
                .andExpect(status().isBadRequest());
        mockMvc.perform(get(STUDENTS + "/search-fields").with(reader()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].name", contains("name", "email")));
    }
}
