// Copyright (c) 2025-2026 sqidram. Licensed under the Apache License, Version 2.0 (see LICENSE).
package com.sqidram.barkousframework.archunit.bad.infrastructure;

import com.sqidram.barkousframework.archunit.bad.application.MutableCommand;
import com.sqidram.barkousframework.kernel.cqrs.CommandHandler;

public class MisplacedHandler implements CommandHandler<MutableCommand, Void> {

    @Override
    public Void handle(MutableCommand command) {
        return null;
    }
}
