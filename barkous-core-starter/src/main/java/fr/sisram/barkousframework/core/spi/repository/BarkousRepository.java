package fr.sisram.barkousframework.core.spi.repository;

import fr.sisram.barkousframework.core.spi.model.domain.DomainModel;
import java.io.Serializable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;
import org.springframework.data.repository.NoRepositoryBean;

@NoRepositoryBean
public interface BarkousRepository<M extends DomainModel<ID>, ID extends Serializable>
        extends JpaRepository<M, ID>, QuerydslPredicateExecutor<M>, JpaSpecificationExecutor<M> {}
