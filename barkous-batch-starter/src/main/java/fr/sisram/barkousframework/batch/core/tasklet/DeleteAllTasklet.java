package fr.sisram.barkousframework.batch.core.tasklet;

import fr.sisram.barkousframework.core.spi.domain.DomainService;
import fr.sisram.barkousframework.exceptions.contract.DomainException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.batch.core.StepContribution;
import org.springframework.batch.core.scope.context.ChunkContext;
import org.springframework.batch.core.step.tasklet.Tasklet;
import org.springframework.batch.repeat.RepeatStatus;

@Slf4j
@RequiredArgsConstructor
public class DeleteAllTasklet<S extends DomainService> implements Tasklet {

    private final S service;

    @Override
    public RepeatStatus execute(StepContribution contribution, ChunkContext chunkContext)
            throws DomainException {
        this.service.deleteAllInBatch();
        return RepeatStatus.FINISHED;
    }
}
