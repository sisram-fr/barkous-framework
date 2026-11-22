package com.sqidram.barkousframework.batch.model;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/** The command line arguments read by {@code BatchCommandLineRunner}. */
@Getter
@RequiredArgsConstructor
public enum BatchCommandLineArguments {
    JOB_NAME("job.name"),
    FORCE("force");
    private final String argumentName;
}
