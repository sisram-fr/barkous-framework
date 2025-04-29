package fr.sisram.barkousframework.batch.core.model;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum BatchCommandLineArguments {
    JOB_NAME("job.name"),
    FORCE("force");
    private final String argumentName;
}
