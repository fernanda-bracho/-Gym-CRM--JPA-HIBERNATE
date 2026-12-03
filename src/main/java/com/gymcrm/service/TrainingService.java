package com.gymcrm.service;

import com.gymcrm.model.Training;

import java.time.LocalDate;
import java.util.List;

public interface TrainingService {


    Training addTraining(String username, String password, String traineeUsername, String trainerUsername,
                         String trainingName, LocalDate trainingDate, Integer trainingDuration);

    List<Training> getTraineeTrainings(String username, String password, LocalDate from, LocalDate to,
                                       String trainerName, String trainingTypeName);

    List<Training> getTrainerTrainings(String username, String password, LocalDate from, LocalDate to,
                                       String traineeName);
}