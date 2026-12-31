// Copyright (c) 2025-2026 sqidram. Licensed under the Apache License, Version 2.0 (see LICENSE).
package com.sqidram.barkousframework.batch.tasklet;

import com.sqidram.barkousframework.kernel.crud.CrudService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.batch.core.scope.context.ChunkContext;
import org.springframework.batch.core.step.StepContribution;
import org.springframework.batch.core.step.tasklet.Tasklet;
import org.springframework.batch.infrastructure.repeat.RepeatStatus;

/**
 * Step that deletes every entity of a {@link CrudService}, for example before a full import.
 *
 * @param <S> service type
 */
@Slf4j
@RequiredArgsConstructor
public class DeleteAllTasklet<S extends CrudService<?, ?>> implements Tasklet {

    private final S service;

    @Override
    public RepeatStatus execute(StepContribution contribution, ChunkContext chunkContext) {
        this.service.deleteAll();
        return RepeatStatus.FINISHED;
    }
}
