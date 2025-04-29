package fr.sisram.barkousframework.batch.core.test;

import static org.junit.jupiter.api.Assertions.assertTrue;

import fr.sisram.barkousframework.batch.core.configuration.BatchConfiguration;
import fr.sisram.barkousframework.batch.core.configuration.BatchConfigurationProperties;
import fr.sisram.barkousframework.batch.core.controller.FakeJobExecutionController;
import fr.sisram.barkousframework.batch.core.service.FakeBatchService;

import org.junit.jupiter.api.Test;
import org.springframework.batch.test.context.SpringBatchTest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureJdbc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.TestExecutionListeners;
import org.springframework.test.context.support.DependencyInjectionTestExecutionListener;
import org.springframework.test.context.support.DirtiesContextTestExecutionListener;
import org.springframework.web.servlet.config.annotation.EnableWebMvc;

import java.util.List;

@SpringBootTest(classes = {BatchServiceTest.class, FakeJobExecutionController.class})
@ComponentScan(
        basePackages = {
            "fr.sisram.barkousframework.batch.core.controller",
            "fr.sisram.barkousframework.batch.core.mapper",
            "fr.sisram.barkousframework.batch.core.service.impl"
        })
@AutoConfigureJdbc
@SpringBatchTest
@EnableWebMvc
@ContextConfiguration(classes = {BatchConfiguration.class, BatchConfigurationProperties.class})
@TestExecutionListeners({
    DependencyInjectionTestExecutionListener.class,
    DirtiesContextTestExecutionListener.class
})
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_CLASS)

public class BatchServiceTest {
    @Autowired private FakeBatchService fakeBatchService;

    @Test
    void shouldReturnJobStatus() throws Exception {
        List<String> jobs = fakeBatchService.getJobNames();
        assertTrue(jobs.stream().anyMatch(item-> item.equalsIgnoreCase("import")));
        assertTrue(jobs.stream().anyMatch(item-> item.equalsIgnoreCase("export-")));
    }
}
