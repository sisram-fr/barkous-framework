package fr.sisram.barkousframework.batch.core.handler;

import org.springframework.boot.ExitCodeGenerator;

public interface ExitHandler extends ExitCodeGenerator {
    void exit();
}
