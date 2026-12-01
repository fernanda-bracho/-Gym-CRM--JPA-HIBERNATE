package com.gymcrm.storage;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.time.LocalDate;
import java.util.List;

public record DataGym(
        List<TraineeRecord> trainees,
        List<TrainerRecord> trainers,
        List<TrainingRecord> trainings
) {

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record TraineeRecord(
            Integer userId,
            String firstName,
            String lastName,
            String username,
            String password,
            boolean active,
            String specialization,
            String dateOfBirth,
            String address
    ) {}

    public record TrainerRecord(
            Integer userId,
            String firstName,
            String lastName,
            String username,
            String password,
            boolean active,
            String specialization
    ) {}

    public record TrainingRecord(
            Integer trainingId,
            Integer traineeId,
            Integer trainerId,
            String trainingName,
            String trainingType,
            @JsonFormat(pattern = "yyyy-MM-dd") LocalDate trainingDate,
            Integer trainingDuration
    ) {}
}