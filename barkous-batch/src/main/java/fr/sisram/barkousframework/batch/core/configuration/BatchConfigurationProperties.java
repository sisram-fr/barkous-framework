package fr.sisram.barkousframework.batch.core.configuration;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Data
@Configuration
@ConfigurationProperties(prefix = "barkous.framework.batch")
public class BatchConfigurationProperties {

    private boolean force = false;
}
