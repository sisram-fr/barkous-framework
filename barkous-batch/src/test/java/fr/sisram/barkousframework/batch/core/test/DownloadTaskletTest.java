package fr.sisram.barkousframework.batch.core.test;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.mockito.Mockito.mock;

import fr.sisram.barkousframework.batch.core.configuration.BatchConfiguration;
import fr.sisram.barkousframework.batch.core.configuration.BatchConfigurationProperties;
import fr.sisram.barkousframework.batch.core.controller.FakeJobExecutionController;
import fr.sisram.barkousframework.batch.core.tasklet.DownloadTasklet;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.batch.core.StepContribution;
import org.springframework.batch.core.scope.context.ChunkContext;
import org.springframework.batch.repeat.RepeatStatus;
import org.springframework.batch.test.context.SpringBatchTest;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureJdbc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.TestExecutionListeners;
import org.springframework.test.context.support.DependencyInjectionTestExecutionListener;
import org.springframework.test.context.support.DirtiesContextTestExecutionListener;
import org.springframework.web.servlet.config.annotation.EnableWebMvc;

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
public class DownloadTaskletTest {

    private DownloadTasklet downloadTasklet;
    private final String testUrl =
            "https://upload.wikimedia.org/wikipedia/fr/thumb/2/2e/Java_Logo.svg/1200px-Java_Logo.svg.png";

    private Path tempDir;

    @BeforeEach
    void setUp() throws Exception {
        tempDir = Files.createTempDirectory("test-download-dir");
        downloadTasklet =
                new DownloadTasklet(
                        testUrl,
                        Paths.get(tempDir.toString(), "test.png").toString(),
                        "token",
                        false);
    }

    @Test
    void shouldDownloadFileSuccessfully() throws Exception {
        StepContribution contribution = mock(StepContribution.class);
        ChunkContext context = mock(ChunkContext.class);

        RepeatStatus result = downloadTasklet.execute(contribution, context);

        assertThat(result).isEqualTo(RepeatStatus.FINISHED);

        File[] files = tempDir.toFile().listFiles();
        assertThat(files).isNotEmpty();
        assertThat(files[0].getName()).endsWith(".png");
    }
}
