// Copyright (c) 2025-2026 sqidram. Licensed under the Apache License, Version 2.0 (see LICENSE).
package com.sqidram.example.course;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.contains;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import com.sqidram.example.SearchEngine;
import com.sqidram.example.StudentApplication;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.context.ImportTestcontainers;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.ApplicationContext;
import org.springframework.http.MediaType;
import org.springframework.orm.jpa.support.OpenEntityManagerInViewInterceptor;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.RequestPostProcessor;

/** The courses API, built on the ready-made CRUD. */
@SpringBootTest(
        classes = StudentApplication.class,
        properties = {
            "spring.datasource.url=jdbc:h2:mem:courses;DB_CLOSE_DELAY=-1",
            "spring.jpa.hibernate.ddl-auto=create-drop"
        })
@AutoConfigureMockMvc
@ImportTestcontainers(SearchEngine.class)
@DirtiesContext
class CourseApiTest {

    private static final String COURSES = "/api/v1/courses";

    @Autowired private MockMvc mockMvc;

    @Autowired private ApplicationContext context;

    @MockitoBean private JwtDecoder jwtDecoder;

    private static RequestPostProcessor admin() {
        return jwt().authorities(new SimpleGrantedAuthority("ROLE_STUDENT_ADMIN"));
    }

    private String add(String code, String title, int credits) throws Exception {
        String body =
                mockMvc.perform(
                                post(COURSES)
                                        .with(admin())
                                        .contentType(MediaType.APPLICATION_JSON)
                                        .content(
                                                "{\"code\":\"%s\",\"title\":\"%s\",\"credits\":%d}"
                                                        .formatted(code, title, credits)))
                        .andExpect(status().isCreated())
                        .andReturn()
                        .getResponse()
                        .getContentAsString();
        return JsonPath.read(body, "$.id").toString();
    }

    @Test
    void createsSearchesAndDeletesCourses() throws Exception {
        add("DDD-101", "Domain-Driven Design", 6);
        String cqrs = add("CQRS-201", "Commands and queries", 3);

        mockMvc.perform(get(COURSES).param("q", "credits:gte:5").with(admin()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[*].code", contains("DDD-101")));

        mockMvc.perform(delete(COURSES + "/" + cqrs).with(admin()))
                .andExpect(status().isNoContent());
        mockMvc.perform(get(COURSES + "/" + cqrs).with(admin())).andExpect(status().isNotFound());
    }

    @Test
    void theLazyTopicsAreLoadedBeforeTheAnswerIsWritten() throws Exception {
        String body =
                mockMvc.perform(
                                post(COURSES)
                                        .with(admin())
                                        .contentType(MediaType.APPLICATION_JSON)
                                        .content(
                                                """
                                                {"code":"HEX-301","title":"Hexagonal architecture",
                                                 "credits":4,"topics":["Ports","Adapters"]}
                                                """))
                        .andExpect(status().isCreated())
                        .andExpect(jsonPath("$.topics", contains("Ports", "Adapters")))
                        .andReturn()
                        .getResponse()
                        .getContentAsString();
        String id = JsonPath.read(body, "$.id").toString();

        mockMvc.perform(get(COURSES + "/" + id).with(admin()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.topics", contains("Ports", "Adapters")));
        mockMvc.perform(get(COURSES).param("q", "code:eq:HEX-301").with(admin()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].topics", contains("Ports", "Adapters")));

        mockMvc.perform(
                        put(COURSES + "/" + id)
                                .with(admin())
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(
                                        """
                                        {"id":%s,"code":"HEX-301","title":"Hexagonal architecture",
                                         "credits":4,"topics":["Adapters","Ports","Rings"]}
                                        """
                                                .formatted(id)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.topics", contains("Adapters", "Ports", "Rings")));
        mockMvc.perform(get(COURSES + "/" + id).with(admin()))
                .andExpect(jsonPath("$.topics", contains("Adapters", "Ports", "Rings")));
    }

    @Test
    void anInvalidCourseIsRefused() throws Exception {
        mockMvc.perform(
                        post(COURSES)
                                .with(admin())
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("{\"code\":\"\",\"title\":\"x\",\"credits\":99}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void theDatabaseSessionIsNotKeptOpenUntilTheAnswerIsWritten() {
        assertThat(context.getBeanNamesForType(OpenEntityManagerInViewInterceptor.class)).isEmpty();
    }
}
