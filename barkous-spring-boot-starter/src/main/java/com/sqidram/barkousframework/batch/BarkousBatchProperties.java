package com.sqidram.barkousframework.batch;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

/** Settings of the batch feature ({@code barkous.batch.*}). */
@Data
@ConfigurationProperties(prefix = "barkous.batch")
public class BarkousBatchProperties {

    /** Stop the running executions of a job before starting it again. */
    private boolean force = false;
}
