package fr.sisram.barkousframework.core.spi.model.domain.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum SortDirectionEnum {
    ASC("asc"),
    DESC("desc"),
    UNSORTED("unsorted");

    private final String label;
}
