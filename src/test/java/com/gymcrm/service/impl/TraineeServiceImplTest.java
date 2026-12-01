package com.gymcrm.service.impl;

import com.gymcrm.dao.TraineeDao;
import com.gymcrm.model.Trainee;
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
class TraineeServiceImplTest {

    @Mock
    private TraineeDao traineeDao;
    @Mock
    private UsernameGenerator usernameGenerator;
    @Mock
    private PasswordGenerator passwordGenerator;

    private TraineeServiceImpl service;

    @BeforeEach
    void setUp() {
        service = new TraineeServiceImpl();
        service.setTraineeDao(traineeDao);
        service.setUsernameGenerator(usernameGenerator);
        service.setPasswordGenerator(passwordGenerator);
    }

    private Trainee newTrainee() {
        Trainee trainee = new Trainee();
        trainee.setFirstName("Juan");
        trainee.setLastName("Perez");
        return trainee;
    }

    @Test
    void create_assignsIdUsernamePasswordAndActive() {
        Trainee trainee = newTrainee();
        when(traineeDao.toList()).thenReturn(List.of());
        when(usernameGenerator.generate("Juan", "Perez")).thenReturn("Juan.Perez");
        when(passwordGenerator.generate()).thenReturn("abcdefghij");

        Trainee result = service.create(trainee);

        assertEquals(1, result.getUserId());
        assertEquals("Juan.Perez", result.getUsername());
        assertEquals("abcdefghij", result.getPassword());
        assertTrue(result.isActive());
        verify(traineeDao).create(trainee);
    }

    @Test
    void create_idContinuesAfterHighestExisting() {
        Trainee first = new Trainee();
        first.setUserId(1);
        Trainee fifth = new Trainee();
        fifth.setUserId(5);
        when(traineeDao.toList()).thenReturn(List.of(first, fifth));
        when(usernameGenerator.generate("Juan", "Perez")).thenReturn("Juan.Perez");
        when(passwordGenerator.generate()).thenReturn("abcdefghij");

        Trainee result = service.create(newTrainee());

        assertEquals(6, result.getUserId());
    }

    @Test
    void create_whenNull_throwsAndDoesNotTouchDao() {
        assertThrows(IllegalArgumentException.class, () -> service.create(null));
        verifyNoInteractions(traineeDao);
    }

    @Test
    void update_delegatesToDao() {
        Trainee trainee = newTrainee();

        service.update(trainee);

        verify(traineeDao).update(trainee);
    }

    @Test
    void delete_delegatesToDao() {
        service.delete(3);

        verify(traineeDao).delete(3);
    }

    @Test
    void select_returnsDaoResult() {
        Trainee trainee = newTrainee();
        when(traineeDao.search(1)).thenReturn(Optional.of(trainee));

        assertEquals(Optional.of(trainee), service.select(1));
    }

    @Test
    void selectAll_returnsDaoList() {
        List<Trainee> trainees = List.of(newTrainee());
        when(traineeDao.toList()).thenReturn(trainees);

        assertEquals(trainees, service.selectAll());
    }
}