package fr.sisram.barkousframework.core.spi.model.predicate.repositories;

import fr.sisram.barkousframework.core.spi.model.predicate.models.UserEntity;
import fr.sisram.barkousframework.core.spi.repository.BarkousRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface UserRepository extends BarkousRepository<UserEntity, Long> {}
