package fr.sisram.barkousframework.batch.core.model;

import java.util.Arrays;

public interface BatchType<T extends BatchType> {
    String getJobName();

    static BatchType getByJobName(Class<? extends BatchType> enumType, String jobName) {
        return Arrays.stream(enumType.getEnumConstants())
                .filter(e -> e.getJobName().equalsIgnoreCase(jobName))
                .findFirst()
                .orElseThrow();
    }
}
