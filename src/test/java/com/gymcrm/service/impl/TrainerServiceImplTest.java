package com.gymcrm.service.impl;

import com.gymcrm.dao.TrainerDao;
import com.gymcrm.model.Trainer;
import com.gymcrm.util.PasswordGenerator;
import com.gymcrm.util.UsernameGenerator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TrainerServiceImplTest {

    @Mock
    private TrainerDao trainerDao;
    @Mock
    private UsernameGenerator usernameGenerator;
    @Mock
    private PasswordGenerator passwordGenerator;

    private TrainerServiceImpl service;

    @BeforeEach
    void setUp() {
        service = new TrainerServiceImpl();
        service.setTrainerDao(trainerDao);
        service.setUsernameGenerator(usernameGenerator);
        service.setPasswordGenerator(passwordGenerator);
    }

    private Trainer newTrainer() {
        Trainer trainer = new Trainer();
        trainer.setFirstName("Ana");
        trainer.setLastName("Lopez");
        return trainer;
    }

    @Test
    void create_assignsIdUsernamePasswordAndActive() {
        Trainer trainer = newTrainer();
        when(trainerDao.toList()).thenReturn(List.of());
        when(usernameGenerator.generate("Ana", "Lopez")).thenReturn("Ana.Lopez");
        when(passwordGenerator.generate()).thenReturn("abcdefghij");

        Trainer result = service.create(trainer);

        assertEquals(1, result.getUserId());
        assertEquals("Ana.Lopez", result.getUsername());
        assertEquals("abcdefghij", result.getPassword());
        assertTrue(result.isActive());
        verify(trainerDao).create(trainer);
    }

    @Test
    void create_whenNull_throwsAndDoesNotTouchDao() {
        assertThrows(IllegalArgumentException.class, () -> service.create(null));
        verifyNoInteractions(trainerDao);
    }

    @Test
    void update_delegatesToDao() {
        Trainer trainer = newTrainer();

        service.update(trainer);

        verify(trainerDao).update(trainer);
    }

    @Test
    void select_returnsDaoResult() {
        Trainer trainer = newTrainer();
        when(trainerDao.search(1)).thenReturn(Optional.of(trainer));

        assertEquals(Optional.of(trainer), service.select(1));
    }

    @Test
    void selectAll_returnsDaoList() {
        List<Trainer> trainers = List.of(newTrainer());
        when(trainerDao.toList()).thenReturn(trainers);

        assertEquals(trainers, service.selectAll());
    }
}