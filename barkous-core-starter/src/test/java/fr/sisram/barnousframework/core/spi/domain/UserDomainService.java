package fr.sisram.barkousframework.core.spi.domain;

import fr.sisram.barkousframework.core.spi.model.predicate.models.UserEntity;
import fr.sisram.barkousframework.core.spi.model.predicate.repositories.UserRepository;
import fr.sisram.barkousframework.core.spi.repository.EntityManagerContext;
import org.springframework.stereotype.Service;

@Service
public class UserDomainService extends BaseDomainService<UserRepository, UserEntity, Long> {

    public UserDomainService(UserRepository repository, EntityManagerContext entityManagerContext) {
        super(repository, entityManagerContext);
    }
}
