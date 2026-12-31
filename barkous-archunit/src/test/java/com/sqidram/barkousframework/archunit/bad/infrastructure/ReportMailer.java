// Copyright (c) 2025-2026 sqidram. Licensed under the Apache License, Version 2.0 (see LICENSE).
package com.sqidram.barkousframework.archunit.bad.infrastructure;

/** Wrongly calls a controller instead of a shared class. */
public class ReportMailer {
    private final ReportController controller = new ReportController();

    public String mail() {
        return controller.report();
    }
}
