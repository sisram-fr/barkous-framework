// Copyright (c) 2025-2026 sqidram. Licensed under the Apache License, Version 2.0 (see LICENSE).
package com.sqidram.barkousframework.batch.tasklet;

import com.sqidram.barkousframework.kernel.error.AlertLevel;
import com.sqidram.barkousframework.kernel.error.InfrastructureException;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.Nullable;
import org.springframework.batch.core.scope.context.ChunkContext;
import org.springframework.batch.core.step.StepContribution;
import org.springframework.batch.core.step.tasklet.Tasklet;
import org.springframework.batch.infrastructure.repeat.RepeatStatus;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.RestClient;

/**
 * Step that downloads a file over HTTP, with an optional bearer token. It can keep a dated copy of
 * the previous file.
 */
@Slf4j
@RequiredArgsConstructor
public class DownloadTasklet implements Tasklet {

    private static final DateTimeFormatter BACKUP_DATE =
            DateTimeFormatter.ofPattern("MMddyyyyHHmmss");

    private final String downloadURL;
    private final String destFile;
    private final @Nullable String authorizationToken;
    private final boolean backupOldFile;

    @Override
    public RepeatStatus execute(StepContribution contribution, ChunkContext chunkContext) {
        log.info("[START] download file {}", destFile);
        try {
            if (backupOldFile) {
                backupFile(Path.of(destFile));
            }
            ResponseEntity<byte[]> response =
                    RestClient.create()
                            .get()
                            .uri(downloadURL)
                            .accept(MediaType.APPLICATION_OCTET_STREAM)
                            .headers(this::addToken)
                            .retrieve()
                            .toEntity(byte[].class);
            byte[] body = response.getBody();
            if (response.getStatusCode().isSameCodeAs(HttpStatus.OK) && body != null) {
                Files.write(Path.of(destFile), body);
            }
        } catch (Exception exception) {
            log.error("Failed to execute Download Tasklet", exception);
            throw new InfrastructureException(
                    "Failed to execute Download Tasklet", AlertLevel.ERROR);
        }
        log.info("[END] download file {}", destFile);
        return RepeatStatus.FINISHED;
    }

    private void addToken(HttpHeaders headers) {
        if (authorizationToken != null && !authorizationToken.isBlank()) {
            headers.setBearerAuth(authorizationToken);
        }
    }

    private static void backupFile(Path file) throws IOException {
        if (Files.exists(file)) {
            Path backup =
                    Path.of(
                            String.join(
                                    "_",
                                    file.toString(),
                                    LocalDateTime.now().format(BACKUP_DATE),
                                    "bkp"));
            Files.move(file, backup);
        }
    }
}
