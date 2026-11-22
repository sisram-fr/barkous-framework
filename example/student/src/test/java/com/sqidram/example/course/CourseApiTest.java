package com.sqidram.example.course;

import static org.hamcrest.Matchers.contains;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import com.sqidram.example.StudentApplication;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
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
@DirtiesContext
class CourseApiTest {

    private static final String COURSES = "/api/v1/courses";

    @Autowired private MockMvc mockMvc;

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
    void anInvalidCourseIsRefused() throws Exception {
        mockMvc.perform(
                        post(COURSES)
                                .with(admin())
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("{\"code\":\"\",\"title\":\"x\",\"credits\":99}"))
                .andExpect(status().isBadRequest());
    }
}
