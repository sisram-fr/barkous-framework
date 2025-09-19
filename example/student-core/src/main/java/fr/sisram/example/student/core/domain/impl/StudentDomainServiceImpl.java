package fr.sisram.example.student.core.domain.impl;

import fr.sisram.barkousframework.core.spi.domain.BaseDomainService;
import fr.sisram.barkousframework.core.spi.repository.EntityManagerContext;
import fr.sisram.example.student.core.domain.StudentDomainService;
import fr.sisram.example.student.core.model.domain.StudentDomainModel;
import fr.sisram.example.student.core.repository.StudentRepository;
import org.springframework.stereotype.Service;

@Service
public class StudentDomainServiceImpl
        extends BaseDomainService<StudentRepository, StudentDomainModel, Long>
        implements StudentDomainService {
    public StudentDomainServiceImpl(
            StudentRepository repository, EntityManagerContext entityManagerContext) {
        super(repository, entityManagerContext);
    }
}
