package com.sqidram.barkousframework.archunit.bad.infrastructure;

import org.springframework.stereotype.Controller;

/** A controller. */
@Controller
public class ReportController {
    public String report() {
        return "report";
    }

    /** Part of the controller: it may use it. */
    class Format {
        String format() {
            return report().toUpperCase(java.util.Locale.ROOT);
        }
    }
}
