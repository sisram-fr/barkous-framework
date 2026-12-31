// Copyright (c) 2025-2026 sqidram. Licensed under the Apache License, Version 2.0 (see LICENSE).
package com.sqidram.barkousframework.archunit.bad.application;

import com.sqidram.barkousframework.kernel.cqrs.Command;

public class MutableCommand implements Command<Void> {

    public String reference = "";
}
