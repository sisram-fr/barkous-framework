package com.sqidram.barkousframework.batch.handler;

import com.sqidram.barkousframework.batch.model.ExitCode;

/**
 * Ends the process with {@code System.exit} and the {@link
 * com.sqidram.barkousframework.batch.model.ExitCode#NO_ERROR} code.
 */
public class SystemExitHandler implements ExitHandler {

    @Override
    public void exit() {
        System.exit(getExitCode());
    }

    @Override
    public int getExitCode() {
        return ExitCode.NO_ERROR.getCode();
    }
}
