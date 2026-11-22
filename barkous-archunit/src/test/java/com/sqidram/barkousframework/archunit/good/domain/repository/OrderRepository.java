package com.sqidram.barkousframework.archunit.good.domain.repository;

import org.jmolecules.ddd.annotation.Repository;

@Repository
public interface OrderRepository {
    boolean exists(String reference);
}
