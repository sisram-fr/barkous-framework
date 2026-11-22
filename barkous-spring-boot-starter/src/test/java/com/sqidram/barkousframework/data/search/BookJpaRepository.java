package com.sqidram.barkousframework.data.search;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface BookJpaRepository
        extends JpaRepository<BookEntity, Long>, JpaSpecificationExecutor<BookEntity> {}
