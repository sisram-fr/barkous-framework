package com.sqidram.barkousframework.archunit.good.platform.time;

import java.time.Instant;

/** Shared technical code: it only uses Java. */
public class SystemClock {
    public Instant now() {
        return Instant.now();
    }
}
