// Copyright (c) 2025-2026 sqidram. Licensed under the Apache License, Version 2.0 (see LICENSE).
package com.sqidram.example.grading;

import static org.awaitility.Awaitility.await;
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
import com.sqidram.example.grading.domain.event.GradeRecordedEvent;
import com.sqidram.example.grading.internal.application.port.StudentRoster;
import com.sqidram.example.student.domain.aggregate.StudentId;
import com.sqidram.example.student.domain.event.StudentEnrolledEvent;
import java.util.Optional;
import java.util.UUID;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.context.ImportTestcontainers;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.modulith.events.CompletedEventPublications;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.event.ApplicationEvents;
import org.springframework.test.context.event.RecordApplicationEvents;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.RequestPostProcessor;

/**
 * The whole story end to end, on H2: create courses, enroll a student, record grades, read the
 * report card. Three modules work together through their public part only.
 */
@SpringBootTest(
        classes = StudentApplication.class,
        properties = {
            "spring.datasource.url=jdbc:h2:mem:grading;DB_CLOSE_DELAY=-1",
            "spring.jpa.hibernate.ddl-auto=create-drop"
        })
@AutoConfigureMockMvc
@RecordApplicationEvents
@ImportTestcontainers(SearchEngine.class)
@DirtiesContext
class GradingApiTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private ApplicationEvents events;
    @Autowired private StudentRoster roster;
    @Autowired private CompletedEventPublications completedEvents;

    @MockitoBean private JwtDecoder jwtDecoder;

    private static RequestPostProcessor admin() {
        return jwt().authorities(new SimpleGrantedAuthority("ROLE_STUDENT_ADMIN"));
    }

    private static RequestPostProcessor teacher() {
        return jwt().authorities(new SimpleGrantedAuthority("ROLE_TEACHER"));
    }

    private static RequestPostProcessor reader() {
        return jwt().authorities(new SimpleGrantedAuthority("ROLE_STUDENT_READER"));
    }

    private String create(String url, String json) throws Exception {
        String body =
                mockMvc.perform(
                                post(url)
                                        .with(admin())
                                        .contentType(MediaType.APPLICATION_JSON)
                                        .content(json))
                        .andExpect(status().isCreated())
                        .andReturn()
                        .getResponse()
                        .getContentAsString();
        return JsonPath.read(body, "$.id").toString();
    }

    private String course(String code, String title, int credits) throws Exception {
        return create(
                "/api/v1/courses",
                "{\"code\":\"%s\",\"title\":\"%s\",\"credits\":%d}"
                        .formatted(code, title, credits));
    }

    /**
     * Enrolls a student, then waits for grading to know it: grading learns it from an event,
     * handled in another thread after the commit.
     */
    private String student(String name, String email) throws Exception {
        String id =
                create(
                        "/api/v1/students",
                        "{\"name\":\"%s\",\"email\":\"%s\"}".formatted(name, email));
        waitUntilGradingKnows(id, name);
        return id;
    }

    private void waitUntilGradingKnows(String id, String name) {
        StudentId studentId = new StudentId(UUID.fromString(id));
        await().until(() -> roster.nameOf(studentId).equals(Optional.of(name)));
    }

    private ResultActions grade(
            RequestPostProcessor who, String student, String term, String course, String grade)
            throws Exception {
        return mockMvc.perform(
                post("/api/v1/students/{id}/terms/{term}/grades", student, term)
                        .with(who)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"courseId\":%s,\"grade\":%s}".formatted(course, grade)));
    }

    @Test
    void theReportCardIsComputedFromTheRecordedGrades() throws Exception {
        String maths = course("MATH-101", "Mathematics", 6);
        String history = course("HIST-101", "History", 3);
        String ada = student("Ada Lovelace", "ada.grades@example.org");

        grade(teacher(), ada, "2026-T1", maths, "12").andExpect(status().isNoContent());
        grade(teacher(), ada, "2026-T1", maths, "16").andExpect(status().isNoContent());
        grade(teacher(), ada, "2026-T1", history, "8").andExpect(status().isNoContent());
        // Another term does not change the report card of 2026-T1
        grade(teacher(), ada, "2026-T2", history, "20").andExpect(status().isNoContent());

        mockMvc.perform(get("/api/v1/students/{id}/terms/2026-T1/report-card", ada).with(reader()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.studentName").value("Ada Lovelace"))
                .andExpect(jsonPath("$.term").value("2026-T1"))
                .andExpect(jsonPath("$.courses.length()").value(2))
                .andExpect(jsonPath("$.courses[0].code").value("MATH-101"))
                .andExpect(jsonPath("$.courses[0].average").value(14.0))
                .andExpect(jsonPath("$.courses[0].passed").value(true))
                .andExpect(jsonPath("$.courses[1].code").value("HIST-101"))
                .andExpect(jsonPath("$.courses[1].passed").value(false))
                .andExpect(jsonPath("$.average").value(12.0))
                .andExpect(jsonPath("$.mention").value("FAIRLY_GOOD"))
                .andExpect(jsonPath("$.earnedCredits").value(6))
                .andExpect(jsonPath("$.totalCredits").value(9));
        Assertions.assertThat(events.stream(GradeRecordedEvent.class)).hasSize(4);
    }

    @Test
    void onlyATeacherRecordsGrades() throws Exception {
        String course = course("PHYS-101", "Physics", 4);
        String bob = student("Bob", "bob.grades@example.org");

        grade(admin(), bob, "2026-T1", course, "12").andExpect(status().isForbidden());
    }

    @Test
    void anInvalidGradeIsRefused() throws Exception {
        String course = course("CHEM-101", "Chemistry", 4);
        String eve = student("Eve", "eve.grades@example.org");

        grade(teacher(), eve, "2026-T1", course, "21")
                .andExpect(status().isBadRequest())
                .andExpect(
                        jsonPath("$.errors[0].message").value("A grade is between 0 and 20: 21"));
        grade(teacher(), eve, "2026-T9", course, "12").andExpect(status().isBadRequest());
    }

    @Test
    void theStudentAndTheCourseMustExist() throws Exception {
        String course = course("BIO-101", "Biology", 2);
        String zoe = student("Zoe", "zoe.grades@example.org");

        grade(teacher(), UUID.randomUUID().toString(), "2026-T1", course, "12")
                .andExpect(status().isNotFound());
        grade(teacher(), zoe, "2026-T1", "999999", "12").andExpect(status().isNotFound());
    }

    @Test
    void theEventsAreStoredUntilTheyAreHandled() throws Exception {
        String lea = student("Lea", "lea.events@example.org");

        // The registry stored the event in the database, then marked it done once handled
        await().until(() ->
                completedEvents.findAll().stream()
                        .anyMatch(publication ->
                                publication.getEvent() instanceof StudentEnrolledEvent event
                                        && event.studentId().value().toString().equals(lea)));
    }

    @Test
    void aNewNameReachesTheReportCard() throws Exception {
        String course = course("GEO-101", "Geography", 2);
        String ada = student("Ada", "ada.rename@example.org");
        grade(teacher(), ada, "2026-T1", course, "15").andExpect(status().isNoContent());

        mockMvc.perform(
                        put("/api/v1/students/{id}/name", ada)
                                .with(admin())
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("{\"name\":\"Ada King\"}"))
                .andExpect(status().isNoContent());
        waitUntilGradingKnows(ada, "Ada King");

        mockMvc.perform(get("/api/v1/students/{id}/terms/2026-T1/report-card", ada).with(reader()))
                .andExpect(jsonPath("$.studentName").value("Ada King"));
    }

    @Test
    void aGradedCourseCannotBeDeleted() throws Exception {
        String graded = course("ART-101", "Art", 2);
        String unused = course("ART-102", "Art history", 2);
        String max = student("Max", "max.delete@example.org");
        grade(teacher(), max, "2026-T1", graded, "11").andExpect(status().isNoContent());

        mockMvc.perform(delete("/api/v1/courses/{id}", graded).with(admin()))
                .andExpect(status().isBadRequest())
                .andExpect(
                        jsonPath("$.errors[0].message")
                                .value("Students have grades in this course"));
        mockMvc.perform(delete("/api/v1/courses/{id}", unused).with(admin()))
                .andExpect(status().isNoContent());
    }

    @Test
    void noReportCardBeforeTheFirstGrade() throws Exception {
        String max = student("Max", "max.grades@example.org");

        mockMvc.perform(get("/api/v1/students/{id}/terms/2026-T1/report-card", max).with(reader()))
                .andExpect(status().isNotFound());
    }
}
