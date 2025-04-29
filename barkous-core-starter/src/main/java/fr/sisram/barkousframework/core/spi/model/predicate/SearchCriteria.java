package fr.sisram.barkousframework.core.spi.model.predicate;

import fr.sisram.barkousframework.core.spi.model.meta.OperationOperator;
import fr.sisram.barkousframework.core.spi.model.meta.SearchOperator;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class SearchCriteria {

    private String key;

    private SearchOperator operation;

    private Object value;

    private OperationOperator operationOperator = OperationOperator.AND;
}
