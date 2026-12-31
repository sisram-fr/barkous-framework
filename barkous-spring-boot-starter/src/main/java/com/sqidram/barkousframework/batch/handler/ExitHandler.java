// Copyright (c) 2025-2026 sqidram. Licensed under the Apache License, Version 2.0 (see LICENSE).
package com.sqidram.barkousframework.batch.handler;

import org.springframework.boot.ExitCodeGenerator;

/** Ends the process once a command line batch is done, with an exit code. */
public interface ExitHandler extends ExitCodeGenerator {
    void exit();
}
