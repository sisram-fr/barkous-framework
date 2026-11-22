package com.sqidram.barkousframework.archunit.badmodules.shop.domain.repository;

/** Hidden: only the shop module uses its repositories. */
public interface CartRepository {
    void save(String id);
}
