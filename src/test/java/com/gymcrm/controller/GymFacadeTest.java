package com.gymcrm.controller;

import com.gymcrm.model.Trainee;
import com.gymcrm.model.Trainer;
import com.gymcrm.model.Training;
import com.gymcrm.service.TraineeService;
import com.gymcrm.service.TrainerService;
import com.gymcrm.service.TrainingService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class GymFacadeTest {

    @Mock
    private TraineeService traineeService;
    @Mock
    private TrainerService trainerService;
    @Mock
    private TrainingService trainingService;

    private GymFacade facade;

    @BeforeEach
    void setUp() {
        facade = new GymFacade(traineeService, trainerService, trainingService);
    }


    @Test
    void createTrainee_delegatesAndReturnsResult() {
        Trainee input = new Trainee();
        Trainee created = new Trainee();
        when(traineeService.create(input)).thenReturn(created);

        assertSame(created, facade.createTrainee(input));
    }

    @Test
    void updateTrainee_delegates() {
        Trainee trainee = new Trainee();
        facade.updateTrainee(trainee);
        verify(traineeService).update(trainee);
    }

    @Test
    void deleteTrainee_delegates() {
        facade.deleteTrainee(1);
        verify(traineeService).delete(1);
    }

    @Test
    void selectTrainee_delegates() {
        facade.selectTrainee(1);
        verify(traineeService).select(1);
    }

    @Test
    void selectAllTrainees_delegates() {
        facade.selectAllTrainees();
        verify(traineeService).selectAll();
    }


    @Test
    void createTrainer_delegatesAndReturnsResult() {
        Trainer input = new Trainer();
        Trainer created = new Trainer();
        when(trainerService.create(input)).thenReturn(created);

        assertSame(created, facade.createTrainer(input));
    }

    @Test
    void updateTrainer_delegates() {
        Trainer trainer = new Trainer();
        facade.updateTrainer(trainer);
        verify(trainerService).update(trainer);
    }

    @Test
    void selectTrainer_delegates() {
        facade.selectTrainer(1);
        verify(trainerService).select(1);
    }

    @Test
    void selectAllTrainers_delegates() {
        facade.selectAllTrainers();
        verify(trainerService).selectAll();
    }


    @Test
    void createTraining_delegatesAndReturnsResult() {
        Training input = new Training();
        Training created = new Training();
        when(trainingService.create(input)).thenReturn(created);

        assertSame(created, facade.createTraining(input));
    }

    @Test
    void selectTraining_delegates() {
        facade.selectTraining(1);
        verify(trainingService).select(1);
    }

    @Test
    void selectAllTrainings_delegates() {
        facade.selectAllTrainings();
        verify(trainingService).selectAll();
    }
}