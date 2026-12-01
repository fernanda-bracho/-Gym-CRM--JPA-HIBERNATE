package com.gymcrm.controller;

import com.gymcrm.model.Trainee;
import com.gymcrm.model.Trainer;
import com.gymcrm.model.Training;
import com.gymcrm.service.TraineeService;
import com.gymcrm.service.TrainerService;
import com.gymcrm.service.TrainingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
public class GymFacade {

    private final TraineeService traineeService;
    private final TrainerService trainerService;
    private final TrainingService trainingService;

    @Autowired
    public GymFacade (TraineeService traineeService,TrainerService trainerService,TrainingService trainingService){
        this.traineeService = traineeService;
        this.trainerService = trainerService;
        this.trainingService = trainingService;

    }

    public Trainee createTrainee(Trainee trainee) {
        return traineeService.create(trainee);
    }

    public void updateTrainee(Trainee trainee) {
        traineeService.update(trainee);
    }

    public void deleteTrainee(int id) {
        traineeService.delete(id);
    }

    public Optional<Trainee> selectTrainee(int id) {
        return traineeService.select(id);
    }

    public List<Trainee> selectAllTrainees() {
        return traineeService.selectAll();
    }

    public Trainer createTrainer(Trainer trainer) {
        return trainerService.create(trainer);
    }

    public void updateTrainer(Trainer trainer) {
        trainerService.update(trainer);
    }

    public Optional<Trainer> selectTrainer(int id) {
        return trainerService.select(id);
    }

    public List<Trainer> selectAllTrainers() {
        return trainerService.selectAll();
    }
    public Training createTraining(Training training) {
        return trainingService.create(training);
    }

    public Optional<Training> selectTraining(int id) {
        return trainingService.select(id);
    }

    public List<Training> selectAllTrainings() {
        return trainingService.selectAll();
    }


}
