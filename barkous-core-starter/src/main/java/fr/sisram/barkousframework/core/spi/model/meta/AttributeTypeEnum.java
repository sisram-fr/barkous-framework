package fr.sisram.barkousframework.core.spi.model.meta;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum AttributeTypeEnum {
    STRING("string"),
    BOOLEAN("boolean"),
    NUMERIC("numeric"),
    UNKNOWN("unknown");

    private final String label;
}
