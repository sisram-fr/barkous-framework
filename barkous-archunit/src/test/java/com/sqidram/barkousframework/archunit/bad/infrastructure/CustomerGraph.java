package com.sqidram.barkousframework.archunit.bad.infrastructure;

import org.springframework.data.neo4j.core.schema.Node;

/** Wrong: a node that does not end with Node. */
@Node
public class CustomerGraph {}
