package com.sqidram.barkousframework.archunit.bad.infrastructure;

import com.sqidram.barkousframework.kernel.search.Queryable;

/** A storage model that carries the search contract: renaming a column would change the API. */
public class OrderTable {

    @Queryable String customer;
}
