package fr.sisram.barkousframework.security.configuration;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Data
@Component
@ConfigurationProperties(prefix = "security")
public class SecurityPropertiesConfig {
    private boolean authEnabled;
    private boolean localDevEnabled;
}
