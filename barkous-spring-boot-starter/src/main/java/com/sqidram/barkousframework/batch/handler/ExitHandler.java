package com.sqidram.barkousframework.batch.handler;

import org.springframework.boot.ExitCodeGenerator;

/** Ends the process once a command line batch is done, with an exit code. */
public interface ExitHandler extends ExitCodeGenerator {
    void exit();
}
