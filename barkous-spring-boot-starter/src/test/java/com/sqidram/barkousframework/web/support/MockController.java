// Copyright (c) 2025-2026 sqidram. Licensed under the Apache License, Version 2.0 (see LICENSE).
package com.sqidram.barkousframework.web.support;

import com.sqidram.barkousframework.kernel.error.AlertLevel;
import com.sqidram.barkousframework.kernel.error.DomainException;
import com.sqidram.barkousframework.kernel.error.InfrastructureException;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/mock")
public class MockController {
    @PostMapping("/validate")
    public String validate() {
        return "OK";
    }

    @GetMapping("/missing-param")
    public String missingParam(@RequestParam String param) {
        return "OK";
    }

    @GetMapping("/type-mismatch")
    public String typeMismatch(@RequestParam Integer param) {
        return "OK";
    }

    @GetMapping("/no-handler")
    public String noHandler() {
        return "OK";
    }

    @GetMapping("/technical-error")
    public String technicalError() {
        throw new InfrastructureException("Technical error", AlertLevel.ERROR);
    }

    @GetMapping("/business-error")
    public String businessError() throws DomainException {
        throw new DomainException("Business error", AlertLevel.ERROR);
    }

    @GetMapping("/unmanaged-error")
    public String unmanagedError() {
        throw new RuntimeException("Unmanaged error");
    }

    @PostMapping("/unreadable-message")
    public String unreadableMessage(@RequestBody String body) {
        return "OK";
    }
}
