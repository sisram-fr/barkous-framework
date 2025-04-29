package fr.sisram.barkousframework.security.configuration;

import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import fr.sisram.barkousframework.security.model.SecurityConfigurationProperties;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;

@SpringBootTest(classes = ApplicationSecurityDisabledConfigurationIT.class)
@ComponentScan(
        basePackages = {
            "fr.sisram.barkousframework.core.configuration",
            "fr.sisram.barkousframework.core.test.controllers",
            "fr.sisram.barkousframework.core.test.service"
        })
@Import({SecurityConfigurationProperties.class, UserDetailConfigMock.class})
@AutoConfigureMockMvc
@TestPropertySource(properties = "barkous.framework.security.auth-enabled=false")
class ApplicationSecurityDisabledConfigurationIT {

    private final MockMvc mockMvc;

    @Autowired
    ApplicationSecurityDisabledConfigurationIT(MockMvc mockMvc) {
        this.mockMvc = mockMvc;
    }

    @Test
    void shouldAllowAccessToProtectedEndpointWhenSecurityIsDisabled() throws Exception {
        mockMvc.perform(MockMvcRequestBuilders.get("/protected")).andExpect(status().isOk());
    }
}
