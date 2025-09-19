package fr.sisram.barkousframework.batch.core.controller;

import static fr.sisram.barkousframework.batch.core.controller.JobExecutionController.BATCH_CONTROLLER_URL;

import fr.sisram.barkousframework.batch.core.model.FakeBatchType;
import fr.sisram.barkousframework.batch.core.service.FakeBatchService;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(BATCH_CONTROLLER_URL)
public class FakeJobExecutionController
        extends JobExecutionController<FakeBatchService, FakeBatchType> {

    public FakeJobExecutionController(FakeBatchService jobService) {
        super(jobService);
    }

    @Override
    @GetMapping(JOBS_CONTROLLER_URL)
    public List<String> getJobNames() {
        return super.getJobNames();
    }
}
