package com.gymcrm.dao.impl;

import com.gymcrm.dao.GenericDao;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.Optional;

public abstract class AbstractDao<T, ID> implements GenericDao<T, ID> {

    protected final Logger log = LoggerFactory.getLogger(getClass());

    @PersistenceContext
    protected EntityManager entityManager;

    private final Class<T> entityClass;

    protected AbstractDao(Class<T> entityClass) {
        this.entityClass = entityClass;
    }

    @Override
    public T save(T entity) {
        entityManager.persist(entity);
        log.info("{} saved with id {}", entityClass.getSimpleName(), identifierOf(entity));
        return entity;
    }

    @Override
    public T update(T entity) {
        T merged = entityManager.merge(entity);
        log.info("{} updated with id {}", entityClass.getSimpleName(), identifierOf(merged));
        return merged;
    }

    @Override
    public Optional<T> findById(ID id) {
        log.debug("Looking for {} with id {}", entityClass.getSimpleName(), id);
        return Optional.ofNullable(entityManager.find(entityClass, id));
    }

    @Override
    public List<T> findAll() {
        log.debug("Listing all {}", entityClass.getSimpleName());
        return entityManager
                .createQuery("select e from " + entityClass.getSimpleName() + " e", entityClass)
                .getResultList();
    }

    @Override
    public void delete(T entity) {
        Object id = identifierOf(entity);
        entityManager.remove(entityManager.contains(entity) ? entity : entityManager.merge(entity));
        log.info("{} deleted with id {}", entityClass.getSimpleName(), id);
    }

    private Object identifierOf(T entity) {
        return entityManager.getEntityManagerFactory().getPersistenceUnitUtil().getIdentifier(entity);
    }
}