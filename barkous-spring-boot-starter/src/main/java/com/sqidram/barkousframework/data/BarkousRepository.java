// Copyright (c) 2025-2026 sqidram. Licensed under the Apache License, Version 2.0 (see LICENSE).
package com.sqidram.barkousframework.data;

import java.io.Serializable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.repository.NoRepositoryBean;

/**
 * Spring Data repository with the {@link JpaSpecificationExecutor} needed by {@link
 * JpaSearchBackend} and {@link JpaCrudService}. Nothing is generated at build time.
 *
 * @param <E> JPA entity type
 * @param <ID> identifier type
 */
@NoRepositoryBean
public interface BarkousRepository<E, ID extends Serializable>
        extends JpaRepository<E, ID>, JpaSpecificationExecutor<E> {}
