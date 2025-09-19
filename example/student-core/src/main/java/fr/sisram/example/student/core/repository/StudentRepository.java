package fr.sisram.example.student.core.repository;

import fr.sisram.barkousframework.core.spi.repository.BarkousRepository;
import fr.sisram.example.student.core.model.domain.StudentDomainModel;
import org.springframework.stereotype.Repository;

@Repository
public interface StudentRepository extends BarkousRepository<StudentDomainModel, Long> {}
