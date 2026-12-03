package com.gymcrm.service.impl;

import com.gymcrm.TestData;
import com.gymcrm.dao.TraineeDao;
import com.gymcrm.dao.TrainerDao;
import com.gymcrm.model.Trainee;
import com.gymcrm.model.Trainer;
import com.gymcrm.model.TrainingType;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthenticationServiceImplTest {

    private static final String PASSWORD = "abcdefghij";

    @Mock
    private TraineeDao traineeDao;
    @Mock
    private TrainerDao trainerDao;
    @InjectMocks
    private AuthenticationServiceImpl service;

    @Test
    void authenticateTrainee_withValidCredentials_returnsTrainee() {
        Trainee trainee = TestData.trainee("Juan", "Perez");
        when(traineeDao.findByUsername("Juan.Perez")).thenReturn(Optional.of(trainee));

        assertSame(trainee, service.authenticateTrainee("Juan.Perez", PASSWORD));
    }

    @Test
    void authenticateTrainee_withWrongPassword_throwsSecurityException() {
        when(traineeDao.findByUsername("Juan.Perez")).thenReturn(Optional.of(TestData.trainee("Juan", "Perez")));

        assertThrows(SecurityException.class, () -> service.authenticateTrainee("Juan.Perez", "wrong"));
    }

    @Test
    void authenticateTrainee_withNullPassword_throwsSecurityException() {
        when(traineeDao.findByUsername("Juan.Perez")).thenReturn(Optional.of(TestData.trainee("Juan", "Perez")));

        assertThrows(SecurityException.class, () -> service.authenticateTrainee("Juan.Perez", null));
    }

    @Test
    void authenticateTrainee_withUnknownUser_throwsSecurityException() {
        when(traineeDao.findByUsername("Nobody.Here")).thenReturn(Optional.empty());

        assertThrows(SecurityException.class, () -> service.authenticateTrainee("Nobody.Here", PASSWORD));
    }

    @Test
    void authenticateTrainer_withValidCredentials_returnsTrainer() {
        Trainer trainer = TestData.trainer("Ana", "Lopez", new TrainingType(1L, "Yoga"));
        when(trainerDao.findByUsername("Ana.Lopez")).thenReturn(Optional.of(trainer));

        assertSame(trainer, service.authenticateTrainer("Ana.Lopez", PASSWORD));
    }

    @Test
    void authenticateTrainer_withWrongPassword_throwsSecurityException() {
        Trainer trainer = TestData.trainer("Ana", "Lopez", new TrainingType(1L, "Yoga"));
        when(trainerDao.findByUsername("Ana.Lopez")).thenReturn(Optional.of(trainer));

        assertThrows(SecurityException.class, () -> service.authenticateTrainer("Ana.Lopez", "wrong"));
    }

    @Test
    void matchesTrainee_returnsTrueOnlyForValidCredentials() {
        when(traineeDao.findByUsername("Juan.Perez")).thenReturn(Optional.of(TestData.trainee("Juan", "Perez")));

        assertTrue(service.matchesTrainee("Juan.Perez", PASSWORD));
        assertFalse(service.matchesTrainee("Juan.Perez", "wrong"));
    }

    @Test
    void matchesTrainer_returnsTrueOnlyForValidCredentials() {
        Trainer trainer = TestData.trainer("Ana", "Lopez", new TrainingType(1L, "Yoga"));
        when(trainerDao.findByUsername("Ana.Lopez")).thenReturn(Optional.of(trainer));

        assertTrue(service.matchesTrainer("Ana.Lopez", PASSWORD));
        assertFalse(service.matchesTrainer("Ana.Lopez", "wrong"));
    }
}