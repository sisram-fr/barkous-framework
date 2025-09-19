package fr.sisram.barkousframework.batch.core.model.job;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.RequiredArgsConstructor;

@Data
@AllArgsConstructor
@RequiredArgsConstructor
public class JobExecutionParameter {
    private String paramName;
    private Object paramValue;
}
