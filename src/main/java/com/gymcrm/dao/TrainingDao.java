package com.gymcrm.dao;

import com.gymcrm.model.Training;

import java.time.LocalDate;
import java.util.List;

public interface TrainingDao {

    Training save(Training training);

    List<Training> findByTraineeCriteria(String traineeUsername, LocalDate from, LocalDate to,
                                         String trainerName, String trainingTypeName);

    List<Training> findByTrainerCriteria(String trainerUsername, LocalDate from, LocalDate to,
                                         String traineeName);
}