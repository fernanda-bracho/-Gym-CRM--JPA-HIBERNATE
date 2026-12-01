package com.gymcrm.util;

import com.gymcrm.dao.TraineeDao;
import com.gymcrm.dao.TrainerDao;
import com.gymcrm.model.Trainee;
import com.gymcrm.model.Trainer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UsernameGeneratorTest {

    @Mock
    private TraineeDao traineeDao;
    @Mock
    private TrainerDao trainerDao;

    private UsernameGenerator generator;

    @BeforeEach
    void setUp() {
        generator = new UsernameGenerator();
        generator.setTraineeDao(traineeDao);
        generator.setTrainerDao(trainerDao);
    }

    private Trainee traineeWithUsername(String username) {
        Trainee trainee = new Trainee();
        trainee.setUsername(username);
        return trainee;
    }

    private Trainer trainerWithUsername(String username) {
        Trainer trainer = new Trainer();
        trainer.setUsername(username);
        return trainer;
    }

    @Test
    void generate_whenNoneTaken_returnsBaseUsername() {
        // Sin stubs: Mockito devuelve listas vacías por defecto
        assertEquals("Juan.Perez", generator.generate("Juan", "Perez"));
    }

    @Test
    void generate_whenTakenByTrainee_addsSerialOne() {
        when(traineeDao.toList()).thenReturn(List.of(traineeWithUsername("Juan.Perez")));

        assertEquals("Juan.Perez1", generator.generate("Juan", "Perez"));
    }

    @Test
    void generate_whenSeveralTaken_addsNextSerial() {
        when(traineeDao.toList()).thenReturn(List.of(
                traineeWithUsername("Juan.Perez"),
                traineeWithUsername("Juan.Perez1")));

        assertEquals("Juan.Perez2", generator.generate("Juan", "Perez"));
    }

    @Test
    void generate_whenTakenByTrainer_addsSerialOne() {
        when(trainerDao.toList()).thenReturn(List.of(trainerWithUsername("Juan.Perez")));

        assertEquals("Juan.Perez1", generator.generate("Juan", "Perez"));
    }

    @Test
    void generate_whenNameIsNull_throwsException() {
        assertThrows(IllegalArgumentException.class, () -> generator.generate(null, "Perez"));
        assertThrows(IllegalArgumentException.class, () -> generator.generate("Juan", null));
    }
}
