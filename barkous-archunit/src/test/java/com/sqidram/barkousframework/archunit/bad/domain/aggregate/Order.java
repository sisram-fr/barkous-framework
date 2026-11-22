package com.sqidram.barkousframework.archunit.bad.domain.aggregate;

import com.sqidram.barkousframework.archunit.bad.application.MutableCommand;

/** In a sub-package of the domain ring, and still depends on the application ring. */
public class Order {
    private final MutableCommand source = new MutableCommand();

    MutableCommand source() {
        return source;
    }
}
