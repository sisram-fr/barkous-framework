package com.sqidram.barkousframework.archunit.bad.application;

import com.sqidram.barkousframework.kernel.search.Queryable;
import org.jmolecules.architecture.cqrs.QueryModel;

/** A read model with the search contract: allowed, even among bad fixtures. */
@QueryModel
public record OrderView(@Queryable String customer) {}
