// Copyright (c) 2025-2026 sqidram. Licensed under the Apache License, Version 2.0 (see LICENSE).
package com.sqidram.barkousframework.batch.writer;

import com.sqidram.barkousframework.kernel.crud.CrudService;
import com.sqidram.barkousframework.kernel.entity.PersistentEntity;
import com.sqidram.barkousframework.mapping.ResourceMapper;
import com.sqidram.barkousframework.mapping.RestResource;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import org.springframework.batch.infrastructure.item.Chunk;
import org.springframework.batch.infrastructure.item.ItemWriter;

/**
 * Writes each chunk of resources through a {@link CrudService}. A failure fails the chunk, so that
 * the skip and retry policy of the step applies (rows are never lost silently).
 *
 * @param <M> entity type
 * @param <ID> identifier type
 * @param <R> resource type read by the step
 */
public class CrudItemWriter<
                M extends PersistentEntity<ID>, ID extends Serializable, R extends RestResource<ID>>
        implements ItemWriter<R> {

    private final CrudService<M, ID> service;
    private final ResourceMapper<M, R> mapper;

    public CrudItemWriter(CrudService<M, ID> service, ResourceMapper<M, R> mapper) {
        this.service = service;
        this.mapper = mapper;
    }

    @Override
    public void write(Chunk<? extends R> chunk) throws Exception {
        List<R> resources = new ArrayList<>(chunk.getItems());
        service.createAll(mapper.toModels(resources));
    }
}
