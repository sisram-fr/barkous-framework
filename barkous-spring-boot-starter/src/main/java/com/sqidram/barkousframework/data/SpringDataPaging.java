package com.sqidram.barkousframework.data;

import com.sqidram.barkousframework.kernel.paging.PageQuery;
import com.sqidram.barkousframework.kernel.paging.PagedResult;
import com.sqidram.barkousframework.kernel.paging.SortOrder;
import com.sqidram.barkousframework.kernel.search.QueryableFields;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

/** Converts the Barkous paging types to and from Spring Data, at the edge of the persistence. */
public final class SpringDataPaging {

    private SpringDataPaging() {}

    /**
     * @param entityType entity whose {@code @Queryable(sortable = true)} fields may be sorted on
     * @throws com.sqidram.barkousframework.kernel.search.InvalidSearchQueryException when a sort
     *     property is not sortable
     */
    public static Pageable toPageable(PageQuery query, Class<?> entityType) {
        List<Sort.Order> orders =
                query.sort().stream()
                        .map(order -> {
                            QueryableFields.requireSortable(entityType, order.property());
                            return order.direction() == SortOrder.Direction.DESC
                                    ? Sort.Order.desc(order.property())
                                    : Sort.Order.asc(order.property());
                        })
                        .toList();
        return PageRequest.of(query.number(), query.size(), Sort.by(orders));
    }

    public static <T> PagedResult<T> toPagedResult(Page<T> page, PageQuery query) {
        return PagedResult.of(page.getContent(), query, page.getTotalElements());
    }
}
