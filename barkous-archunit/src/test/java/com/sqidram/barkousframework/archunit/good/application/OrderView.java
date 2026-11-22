package com.sqidram.barkousframework.archunit.good.application;

import com.sqidram.barkousframework.kernel.search.Queryable;
import org.jmolecules.architecture.cqrs.QueryModel;

/** A read model: it carries the search contract. */
@QueryModel
public record OrderView(String id, @Queryable String customer) {}
