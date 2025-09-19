package fr.sisram.barkousframework.batch.core.model.job;

import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class JobSummary {
    private Long id;
    private String jobName;
    private String status;
    private LocalDateTime createDate;
    private LocalDateTime lastUpdateDate;
    private LocalDateTime endDate;
}
