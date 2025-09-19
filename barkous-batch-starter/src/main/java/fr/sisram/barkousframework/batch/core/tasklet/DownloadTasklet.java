package fr.sisram.barkousframework.batch.core.tasklet;

import fr.sisram.barkousframework.exceptions.contract.InfrastructureException;
import fr.sisram.barkousframework.exceptions.contract.errorpayload.AlertLevel;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.Arrays;
import java.util.Date;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.batch.core.StepContribution;
import org.springframework.batch.core.scope.context.ChunkContext;
import org.springframework.batch.core.step.tasklet.Tasklet;
import org.springframework.batch.repeat.RepeatStatus;
import org.springframework.http.*;
import org.springframework.http.converter.ByteArrayHttpMessageConverter;
import org.springframework.web.client.RestTemplate;

@Slf4j
@RequiredArgsConstructor
public class DownloadTasklet implements Tasklet {

    private final String downloadURL;
    private final String destFile;
    private final String authorizationToken;
    private final boolean backupOldFile;
    String pattern = "MMddyyyyHHmmss";

    @Override
    public RepeatStatus execute(StepContribution contribution, ChunkContext chunkContext) {
        log.info("[START] download file {}", destFile);
        RestTemplate restTemplate = new RestTemplate();
        restTemplate.getMessageConverters().add(new ByteArrayHttpMessageConverter());
        HttpHeaders headers = new HttpHeaders();
        headers.setAccept(Arrays.asList(MediaType.APPLICATION_OCTET_STREAM));
        if (!StringUtils.isEmpty(authorizationToken)) {
            headers.add("Authorization", "Bearer " + authorizationToken);
        }

        try {
            if (backupOldFile) {
                this.backupFile(destFile);
            }
            HttpEntity<String> entity = new HttpEntity<String>(headers);
            ResponseEntity<byte[]> response =
                    restTemplate.exchange(downloadURL, HttpMethod.GET, entity, byte[].class);
            if (response.getStatusCode().equals(HttpStatus.OK)) {
                Files.write(new File(destFile).toPath(), response.getBody());
            }
        } catch (Exception exception) {
            log.error("Failed to execute Download Tasklet", exception);
            throw new InfrastructureException(
                    "Failed to execute Download Tasklet", AlertLevel.ERROR);
        }
        log.info("[END] download file {}", destFile);
        return RepeatStatus.FINISHED;
    }

    private void backupFile(String destFile) throws IOException {
        DateFormat df = new SimpleDateFormat(pattern);
        if (Files.exists(Paths.get(destFile))) {
            Files.copy(
                    Paths.get(destFile),
                    Paths.get(String.join("_", destFile, df.format(new Date()), "bkp")));
            Files.delete(Paths.get(destFile));
        }
    }
}
