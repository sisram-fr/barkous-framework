package fr.sisram.barkousframework.security.model;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Data
@Configuration
@ConfigurationProperties(prefix = "barkous.framework.security")
public class SecurityConfigurationProperties {

    private boolean authEnabled = true;
}
