package com.gymcrm.dao.impl;

import com.gymcrm.dao.TrainingTypeDao;
import com.gymcrm.model.TrainingType;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class TrainingTypeDaoImpl implements TrainingTypeDao {

    private static final Logger log = LoggerFactory.getLogger(TrainingTypeDaoImpl.class);

    @PersistenceContext
    private EntityManager entityManager;

    @Override
    public List<TrainingType> findAll() {
        log.debug("Listing all training types");
        return entityManager
                .createQuery("select t from TrainingType t order by t.id", TrainingType.class)
                .getResultList();
    }

    @Override
    public Optional<TrainingType> findById(Long id) {
        log.debug("Looking for training type with id {}", id);
        return Optional.ofNullable(entityManager.find(TrainingType.class, id));
    }

    @Override
    public Optional<TrainingType> findByName(String name) {
        log.debug("Looking for training type by name {}", name);
        List<TrainingType> result = entityManager
                .createQuery("select t from TrainingType t where t.name = :name", TrainingType.class)
                .setParameter("name", name)
                .getResultList();
        return result.stream().findFirst();
    }
}