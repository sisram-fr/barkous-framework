package fr.sisram.barkousframework.batch.core.handler.impl;

import fr.sisram.barkousframework.batch.core.handler.ExitHandler;
import fr.sisram.barkousframework.batch.core.model.ExitCode;

public class ExitHandlerImpl implements ExitHandler {

    @Override
    public void exit() {
        System.exit(getExitCode());
    }

    @Override
    public int getExitCode() {
        return ExitCode.NO_ERROR.getCode();
    }
}
