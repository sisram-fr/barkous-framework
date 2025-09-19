package fr.sisram.barkousframework.batch.core.model;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum ExitCode {
    NO_ERROR(10),
    INFRASTRUCTURE_ERROR(20),
    DOMAIN_ERROR(30),
    UNHANDLED_ERROR(40);
    private int code;
}
