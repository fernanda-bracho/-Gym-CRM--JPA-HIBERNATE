package com.gymcrm.dao.impl;

import com.gymcrm.dao.TrainingDao;
import com.gymcrm.model.Training;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public class TrainingDaoImpl extends AbstractDao<Training, Long> implements TrainingDao {

    private static final String TRAINEE_CRITERIA_QUERY = """
            select tr from Training tr
            join fetch tr.trainee trainee
            join fetch trainee.user traineeUser
            join fetch tr.trainer trainer
            join fetch trainer.user trainerUser
            where traineeUser.username = :username
              and (:fromDate is null or tr.trainingDate >= :fromDate)
              and (:toDate is null or tr.trainingDate <= :toDate)
              and (:trainerName is null
                   or lower(trainerUser.firstName) = :trainerName
                   or lower(trainerUser.lastName) = :trainerName)
              and (:trainingType is null or tr.trainingType.name = :trainingType)
            order by tr.trainingDate
            """;

    private static final String TRAINER_CRITERIA_QUERY = """
            select tr from Training tr
            join fetch tr.trainee trainee
            join fetch trainee.user traineeUser
            join fetch tr.trainer trainer
            join fetch trainer.user trainerUser
            where trainerUser.username = :username
              and (:fromDate is null or tr.trainingDate >= :fromDate)
              and (:toDate is null or tr.trainingDate <= :toDate)
              and (:traineeName is null
                   or lower(traineeUser.firstName) = :traineeName
                   or lower(traineeUser.lastName) = :traineeName)
            order by tr.trainingDate
            """;

    public TrainingDaoImpl() {
        super(Training.class);
    }

    @Override
    public List<Training> findByTraineeCriteria(String traineeUsername, LocalDate from, LocalDate to,
                                                String trainerName, String trainingTypeName) {
        log.debug("Searching Trainee trainings with criteria: from={}, to={}, trainerName={}, type={}",
                from, to, trainerName, trainingTypeName);
        return entityManager.createQuery(TRAINEE_CRITERIA_QUERY, Training.class)
                .setParameter("username", traineeUsername)
                .setParameter("fromDate", from)
                .setParameter("toDate", to)
                .setParameter("trainerName", lowerOrNull(trainerName))
                .setParameter("trainingType", trainingTypeName)
                .getResultList();
    }

    @Override
    public List<Training> findByTrainerCriteria(String trainerUsername, LocalDate from, LocalDate to,
                                                String traineeName) {
        log.debug("Searching Trainer trainings with criteria: from={}, to={}, traineeName={}",
                from, to, traineeName);
        return entityManager.createQuery(TRAINER_CRITERIA_QUERY, Training.class)
                .setParameter("username", trainerUsername)
                .setParameter("fromDate", from)
                .setParameter("toDate", to)
                .setParameter("traineeName", lowerOrNull(traineeName))
                .getResultList();
    }

    private String lowerOrNull(String value) {
        return value == null ? null : value.toLowerCase();
    }
}