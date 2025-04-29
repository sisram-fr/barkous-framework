package fr.sisram.barkousframework.core.spi.repository;

import fr.sisram.barkousframework.core.spi.model.domain.DomainModel;
import fr.sisram.barkousframework.core.spi.model.meta.DataAttribute;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Path;
import jakarta.persistence.criteria.Root;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;
import org.apache.commons.lang3.StringUtils;
import org.hibernate.Session;
import org.hibernate.metamodel.MappingMetamodel;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;

@Component
public class EntityManagerContext {

    @PersistenceContext private EntityManager entityManager;

    public String getEntityName(Class<? extends DomainModel> entityClass) {
        try {
            var sessionFactory = entityManager.unwrap(Session.class).getSessionFactory();
            var descriptor =
                    ((MappingMetamodel) sessionFactory.getMetamodel())
                            .getEntityDescriptor(entityClass);
            return StringUtils.uncapitalize(
                    StringUtils.substringAfterLast(descriptor.getEntityName(), "."));
        } catch (Exception ex) {
            throw new IllegalStateException(
                    "Unable to resolve entity name for: " + entityClass.getName(), ex);
        }
    }

    public List<DataAttribute> getQueryableAttributes(Class<?> entityClass) {
        return Arrays.stream(entityClass.getDeclaredFields())
                .filter(field -> isSimpleType(field.getType()))
                .map(field -> new DataAttribute(field.getName(), field.getType().getSimpleName()))
                .collect(Collectors.toList());
    }

    public Page<String> findDistinctValues(
            String field, String startsWith, Pageable pageable, Class<?> entityType) {

        CriteriaBuilder cb = entityManager.getCriteriaBuilder();

        // === 1. Query principale ===
        CriteriaQuery<String> query = cb.createQuery(String.class);
        Root<?> root = query.from(entityType);
        Path<String> path = root.get(field);

        query.select(path).distinct(true);
        if (startsWith != null) {
            query.where(cb.like(cb.lower(path), startsWith.toLowerCase() + "%"));
        }
        query.orderBy(cb.asc(path));

        TypedQuery<String> typedQuery = entityManager.createQuery(query);
        typedQuery.setFirstResult((int) pageable.getOffset());
        typedQuery.setMaxResults(pageable.getPageSize());
        List<String> results = typedQuery.getResultList();

        // === 2. Query COUNT DISTINCT ===
        CriteriaQuery<Long> countQuery = cb.createQuery(Long.class);
        Root<?> countRoot = countQuery.from(entityType);
        Path<String> countPath = countRoot.get(field);

        countQuery.select(cb.countDistinct(countPath));
        if (startsWith != null) {
            countQuery.where(cb.like(cb.lower(countPath), startsWith.toLowerCase() + "%"));
        }

        Long total = entityManager.createQuery(countQuery).getSingleResult();

        return new PageImpl<>(results, pageable, total);
    }

    private boolean isSimpleType(Class<?> type) {
        return String.class.equals(type)
                || Number.class.isAssignableFrom(type)
                || type.isPrimitive()
                || type.isEnum()
                || Boolean.class.equals(type);
    }
}
