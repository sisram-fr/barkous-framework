package fr.sisram.barkousframework.core.spi.model.data;

import fr.sisram.barkousframework.core.spi.model.data.spi.RestPayloadMetadata;
import fr.sisram.barkousframework.core.spi.model.domain.DomainModel;
import fr.sisram.barkousframework.core.spi.model.domain.enums.SortDirectionEnum;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import lombok.Data;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Sort;

@Data
public class RestDomainMetaDataImpl<ID extends Serializable, M extends DomainModel<ID>>
        implements RestPayloadMetadata {

    private long totalElements;
    private int totalPages;
    private int currentPage;
    private int pageSize;
    private SortDirectionEnum sortDirection;
    private List<String> sortColumns;

    public RestDomainMetaDataImpl(PageImpl<M> pageImpl) {
        this.pageSize = pageImpl.getSize();
        this.totalElements = pageImpl.getTotalElements();
        this.currentPage = pageImpl.getNumber();
        this.totalPages = pageImpl.getTotalPages();
        this.sortDirection = SortDirectionEnum.UNSORTED;
        this.sortColumns = new ArrayList<>();
        this.populateExtraSortMetadata(pageImpl);
    }

    private void populateExtraSortMetadata(PageImpl<M> pageImpl) {
        this.sortDirection = SortDirectionEnum.UNSORTED;
        Sort sort = pageImpl.getPageable().getSort();
        List<Sort.Order> orders = sort.stream().toList();

        this.sortColumns = orders.stream().map(Sort.Order::getProperty).toList();
        if (!orders.isEmpty()) {
            this.sortDirection = SortDirectionEnum.valueOf(orders.get(0).getDirection().name());
        }
    }
}
