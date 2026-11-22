package com.sqidram.barkousframework.archunit.bad.infrastructure;

/** Wrongly calls a controller instead of a shared class. */
public class ReportMailer {
    private final ReportController controller = new ReportController();

    public String mail() {
        return controller.report();
    }
}
