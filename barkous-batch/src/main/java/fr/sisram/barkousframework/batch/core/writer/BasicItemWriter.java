package fr.sisram.barkousframework.batch.core.writer;

import fr.sisram.barkousframework.core.spi.domain.DomainService;
import fr.sisram.barkousframework.core.spi.mapper.AbstractMapper;
import fr.sisram.barkousframework.core.spi.model.data.spi.DomainPayload;
import fr.sisram.barkousframework.core.spi.model.domain.DomainModel;
import java.io.Serializable;
import java.util.List;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.batch.item.Chunk;
import org.springframework.batch.item.ItemWriter;

@Data
@Slf4j
@RequiredArgsConstructor
public class BasicItemWriter<
                S extends DomainService<M, ID>,
                D extends DomainPayload<ID>,
                ID extends Serializable,
                T extends AbstractMapper<M, D>,
                M extends DomainModel<ID>>
        implements ItemWriter<D> {
    private final S service;
    private final T mapper;

    @Override
    public void write(Chunk<? extends D> chunk) throws Exception {
        List<M> entities = (List<M>) mapper.datasToModelsMapper((Iterable<D>) chunk.getItems());
        try {
            this.service.create(entities);
        } catch (Exception exception) {
            log.error("Unable to save entities", exception);
        }
    }
}
