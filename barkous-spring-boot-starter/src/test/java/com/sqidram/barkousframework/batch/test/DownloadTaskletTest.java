// Copyright (c) 2025-2026 sqidram. Licensed under the Apache License, Version 2.0 (see LICENSE).
package com.sqidram.barkousframework.batch.test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;

import com.sqidram.barkousframework.batch.tasklet.DownloadTasklet;
import com.sqidram.barkousframework.kernel.error.InfrastructureException;
import com.sun.net.httpserver.HttpServer;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.batch.core.scope.context.ChunkContext;
import org.springframework.batch.core.step.StepContribution;
import org.springframework.batch.infrastructure.repeat.RepeatStatus;

/** Downloads from a local HTTP server: no network access needed. */
class DownloadTaskletTest {

    private static final byte[] CONTENT = "file content".getBytes(StandardCharsets.UTF_8);

    @TempDir Path tempDir;

    private HttpServer server;
    private final AtomicReference<String> receivedAuthorization = new AtomicReference<>();

    @BeforeEach
    void startServer() throws Exception {
        server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext(
                "/file.png",
                exchange -> {
                    receivedAuthorization.set(
                            exchange.getRequestHeaders().getFirst("Authorization"));
                    exchange.sendResponseHeaders(200, CONTENT.length);
                    exchange.getResponseBody().write(CONTENT);
                    exchange.close();
                });
        server.start();
    }

    @AfterEach
    void stopServer() {
        server.stop(0);
    }

    private String url(String path) {
        return "http://127.0.0.1:" + server.getAddress().getPort() + path;
    }

    @Test
    void downloadsTheFileWithTheBearerToken() throws Exception {
        Path destination = tempDir.resolve("test.png");
        DownloadTasklet tasklet =
                new DownloadTasklet(url("/file.png"), destination.toString(), "token", false);

        RepeatStatus result =
                tasklet.execute(mock(StepContribution.class), mock(ChunkContext.class));

        assertThat(result).isEqualTo(RepeatStatus.FINISHED);
        assertThat(Files.readAllBytes(destination)).isEqualTo(CONTENT);
        assertThat(receivedAuthorization.get()).isEqualTo("Bearer token");
    }

    @Test
    void backsUpThePreviousFile() throws Exception {
        Path destination = tempDir.resolve("test.png");
        Files.writeString(destination, "old");
        DownloadTasklet tasklet =
                new DownloadTasklet(url("/file.png"), destination.toString(), null, true);

        tasklet.execute(mock(StepContribution.class), mock(ChunkContext.class));

        assertThat(Files.readAllBytes(destination)).isEqualTo(CONTENT);
        try (var files = Files.list(tempDir)) {
            assertThat(files.filter(f -> f.getFileName().toString().endsWith("_bkp"))).hasSize(1);
        }
        assertThat(receivedAuthorization.get()).isNull();
    }

    @Test
    void failedDownloadIsAnInfrastructureError() {
        DownloadTasklet tasklet =
                new DownloadTasklet(url("/missing"), tempDir.resolve("x").toString(), null, false);

        assertThatThrownBy(() ->
                        tasklet.execute(mock(StepContribution.class), mock(ChunkContext.class)))
                .isInstanceOf(InfrastructureException.class);
    }
}
