// Copyright (c) 2025-2026 sqidram. Licensed under the Apache License, Version 2.0 (see LICENSE).
package com.sqidram.barkousframework.batch.test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.sqidram.barkousframework.batch.BarkousBatchAutoConfiguration;
import com.sqidram.barkousframework.batch.configuration.BatchConfiguration;
import com.sqidram.barkousframework.batch.controller.FakeJobExecutionController;
import com.sqidram.barkousframework.batch.service.FakeBatchService;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.batch.test.context.SpringBatchTest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.ImportAutoConfiguration;
import org.springframework.boot.batch.autoconfigure.BatchAutoConfiguration;
import org.springframework.boot.batch.jdbc.autoconfigure.BatchJdbcAutoConfiguration;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureJdbc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.TestExecutionListeners;
import org.springframework.test.context.support.DependencyInjectionTestExecutionListener;
import org.springframework.test.context.support.DirtiesContextTestExecutionListener;
import org.springframework.web.servlet.config.annotation.EnableWebMvc;

@SpringBootTest(classes = {BatchServiceTest.class, FakeJobExecutionController.class})
@ComponentScan(
        basePackages = {
            "com.sqidram.barkousframework.batch.controller",
            "com.sqidram.barkousframework.batch.service"
        })
@AutoConfigureJdbc
@SpringBatchTest
@EnableWebMvc
@ContextConfiguration(classes = BatchConfiguration.class)
@ImportAutoConfiguration({
    BatchAutoConfiguration.class,
    BatchJdbcAutoConfiguration.class,
    BarkousBatchAutoConfiguration.class
})
@TestExecutionListeners({
    DependencyInjectionTestExecutionListener.class,
    DirtiesContextTestExecutionListener.class
})
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_CLASS)
public class BatchServiceTest {
    @Autowired private FakeBatchService fakeBatchService;
    @Autowired private JdbcTemplate jdbcTemplate;

    @Test
    void shouldReturnJobStatus() throws Exception {
        List<String> jobs = fakeBatchService.getJobNames();
        assertTrue(jobs.stream().anyMatch(item -> item.equalsIgnoreCase("import")));
        assertTrue(jobs.stream().anyMatch(item -> item.equalsIgnoreCase("export")));
    }

    /** Since Spring Boot 4, the job history is only kept in the database with batch-jdbc. */
    @Test
    void theJobHistoryIsStoredInTheDatabase() {
        Integer instances =
                jdbcTemplate.queryForObject(
                        "select count(*) from BATCH_JOB_INSTANCE", Integer.class);
        assertEquals(0, instances);
    }
}
