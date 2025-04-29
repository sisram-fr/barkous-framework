package fr.sisram.barkousframework.security.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class SecurityTestController {
    @GetMapping("/users")
    public String publicEndpoint() {
        return "users";
    }

    @GetMapping("/protected")
    public String protectedEndpoint() {
        return "Protected";
    }

    @GetMapping("/local-dev")
    public String localDevEndpoint() {
        return "Local Dev";
    }

    @GetMapping("/actuator/health")
    public String actuatorEndpoint() {
        return "Actuator";
    }

    @GetMapping("/error")
    public String errorEndpoint() {
        return "Error";
    }
}
