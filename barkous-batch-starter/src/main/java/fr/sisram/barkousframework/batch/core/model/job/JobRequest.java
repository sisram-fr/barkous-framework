package fr.sisram.barkousframework.batch.core.model.job;

import fr.sisram.barkousframework.batch.core.model.BatchType;
import java.util.ArrayList;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
public class JobRequest<J extends BatchType<J>> {
    private J job;
    private List<JobExecutionParameter> jobExecutionParameters = new ArrayList<>();
}
