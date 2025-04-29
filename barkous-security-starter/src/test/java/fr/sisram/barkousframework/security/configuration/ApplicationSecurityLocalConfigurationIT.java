package fr.sisram.barkousframework.security.configuration;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import fr.sisram.barkousframework.security.filter.LocalDevelopmentAnonymousAuthenticationFilter;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Import;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.web.FilterChainProxy;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;

@SpringBootTest(classes = ApplicationSecurityLocalConfigurationIT.class)
@ComponentScan(
        basePackages = {
            "fr.sisram.barkousframework.core.configuration",
            "fr.sisram.barkousframework.core.test.controllers",
            "fr.sisram.barkousframework.core.test.service",
            "fr.sisram.barkousframework.core.spi.security.filters"
        })
@Import({SecurityPropertiesConfig.class, UserDetailConfigMock.class})
@ActiveProfiles(value = "dev")
@AutoConfigureMockMvc
@TestPropertySource(properties = "barkous.framework.security.auth-enabled=false")
class ApplicationSecurityLocalConfigurationIT {

    private final MockMvc mockMvc;

    private final FilterChainProxy springSecurityFilterChain;

    private static String TOKEN =
            "Bearer"
                + " eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJzdWIiOiIxMjM0NTY3ODkwIiwidXNlcm5hbWUiOiJ0ZXN0VXNlciIsImVtYWlsIjoibWFpbEBtYWlsLmNvbSIsImlhdCI6MTk5OTI1OTAyMn0.nCfmsydlhkvB4y_Fa8CW2UzFKKGIpyBfnpMJb138pus";

    @Autowired
    ApplicationSecurityLocalConfigurationIT(
            MockMvc mockMvc, FilterChainProxy springSecurityFilterChain) {
        this.mockMvc = mockMvc;
        this.springSecurityFilterChain = springSecurityFilterChain;
    }

    @Test
    void shouldHaveLocalDevelopmentAnonymousAuthenticationFilterInFilterChain() throws Exception {
        MvcResult result =
                mockMvc.perform(
                                MockMvcRequestBuilders.get("/protected")
                                        .header("Authorization", TOKEN))
                        .andReturn();
        MockHttpServletResponse response = result.getResponse();
        assertNotNull(response);
        assertTrue(
                springSecurityFilterChain.getFilters("/protected").stream()
                        .anyMatch(LocalDevelopmentAnonymousAuthenticationFilter.class::isInstance));
    }
}
