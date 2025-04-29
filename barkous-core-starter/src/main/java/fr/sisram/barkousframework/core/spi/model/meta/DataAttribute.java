package fr.sisram.barkousframework.core.spi.model.meta;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class DataAttribute {

    private String attributeName;
    private String attributeType;
}
