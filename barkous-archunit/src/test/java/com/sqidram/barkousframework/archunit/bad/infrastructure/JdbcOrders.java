package com.sqidram.barkousframework.archunit.bad.infrastructure;

import org.jmolecules.architecture.hexagonal.SecondaryAdapter;

@SecondaryAdapter
public class JdbcOrders {
    public void save() {}
}
