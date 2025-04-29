package fr.sisram.barkousframework.security.configuration;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import fr.sisram.barkousframework.security.filter.AuthenticationChecksFilter;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Import;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors;
import org.springframework.security.web.FilterChainProxy;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;

@SpringBootTest(classes = ApplicationSecurityEnabledConfigurationIT.class)
@ComponentScan(
        basePackages = {
            "fr.sisram.barkousframework.core.configuration",
            "fr.sisram.barkousframework.core.test.controllers",
            "fr.sisram.barkousframework.core.test.service",
            "fr.sisram.barkousframework.core.spi.security.filters"
        })
@Import({SecurityPropertiesConfig.class, UserDetailConfigMock.class})
@AutoConfigureMockMvc
@TestPropertySource(properties = "barkous.framework.security.auth-enabled=true")
class ApplicationSecurityEnabledConfigurationIT {

    private final MockMvc mockMvc;

    private final FilterChainProxy springSecurityFilterChain;

    private static String TOKEN =
            "Bearer"
                + " eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJzdWIiOiIxMjM0NTY3ODkwIiwidXNlcm5hbWUiOiJ0ZXN0VXNlciIsImVtYWlsIjoibWFpbEBtYWlsLmNvbSIsImlhdCI6MTk5OTI1OTAyMn0.nCfmsydlhkvB4y_Fa8CW2UzFKKGIpyBfnpMJb138pus";

    @Autowired
    ApplicationSecurityEnabledConfigurationIT(
            MockMvc mockMvc, FilterChainProxy springSecurityFilterChain) {
        this.mockMvc = mockMvc;
        this.springSecurityFilterChain = springSecurityFilterChain;
    }

    @Test
    void shouldAllowAccessToPublicEndpoint() throws Exception {
        mockMvc.perform(MockMvcRequestBuilders.get("/users")).andExpect(status().isOk());
    }

    @Test
    void shouldDenyAccessToProtectedEndpointWithoutAuthentication() throws Exception {
        mockMvc.perform(MockMvcRequestBuilders.get("/protected"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void shouldAllowAccessToProtectedEndpointWithAuthentication() throws Exception {
        mockMvc.perform(
                        MockMvcRequestBuilders.get("/protected")
                                .header("Authorization", TOKEN)
                                .with(
                                        SecurityMockMvcRequestPostProcessors.user("testUser")
                                                .password("wrongPassword")
                                                .roles("USER")))
                .andExpect(status().isOk());
    }

    @Test
    void shouldDenyAccessToProtectedEndpointWithWrongAuthentication() throws Exception {
        mockMvc.perform(
                        MockMvcRequestBuilders.get("/protected")
                                .with(
                                        SecurityMockMvcRequestPostProcessors.user("testUser")
                                                .password("wrongPassword")
                                                .roles("USER")))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void shouldDenyAccessToProtectedEndpointWithWrongHeader() throws Exception {
        mockMvc.perform(
                        MockMvcRequestBuilders.get("/protected")
                                .header("wrong-header", "wrong-value")
                                .with(
                                        SecurityMockMvcRequestPostProcessors.user("testUser")
                                                .password("password")
                                                .roles("USER")))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void shouldAllowAccessToProtectedEndpointWithGoodHeader() throws Exception {
        mockMvc.perform(
                        MockMvcRequestBuilders.get("/protected")
                                .header("Authorization", TOKEN)
                                .with(
                                        SecurityMockMvcRequestPostProcessors.user("testUser")
                                                .password("password")
                                                .roles("USER")))
                .andExpect(status().isOk());
    }

    @Test
    void shouldDenyAccessToProtectedEndpointWithWrongMethod() throws Exception {
        mockMvc.perform(
                        MockMvcRequestBuilders.post("/protected")
                                .with(
                                        SecurityMockMvcRequestPostProcessors.user("testUser")
                                                .password("password")
                                                .roles("USER")))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void shouldAllowAccessToProtectedEndpointWithGoodMethod() throws Exception {
        mockMvc.perform(
                        MockMvcRequestBuilders.get("/protected")
                                .header("Authorization", TOKEN)
                                .with(
                                        SecurityMockMvcRequestPostProcessors.user("testUser")
                                                .password("password")
                                                .roles("USER")))
                .andExpect(status().isOk());
    }

    @Test
    void shouldAllowAccessToActuatorEndpoint() throws Exception {
        mockMvc.perform(MockMvcRequestBuilders.get("/actuator/health")).andExpect(status().isOk());
    }

    @Test
    void shouldAllowAccessToErrorEndpoint() throws Exception {
        mockMvc.perform(MockMvcRequestBuilders.get("/error")).andExpect(status().isOk());
    }

    @Test
    void shouldHaveAuthenticationChecksFilterInFilterChain() throws Exception {
        MvcResult result =
                mockMvc.perform(
                                MockMvcRequestBuilders.get("/protected")
                                        .with(
                                                SecurityMockMvcRequestPostProcessors.user(
                                                                "testUser")
                                                        .password("password")
                                                        .roles("USER")))
                        .andReturn();

        MockHttpServletResponse response = result.getResponse();
        assertNotNull(response);
        assertTrue(
                springSecurityFilterChain.getFilters("/protected").stream()
                        .anyMatch(AuthenticationChecksFilter.class::isInstance));
    }
}
