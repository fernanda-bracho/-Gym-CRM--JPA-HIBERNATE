package com.gymcrm.service.impl;

import com.gymcrm.dao.TrainingDao;
import com.gymcrm.model.Training;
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
class TrainingServiceImplTest {

    @Mock
    private TrainingDao trainingDao;

    private TrainingServiceImpl service;

    @BeforeEach
    void setUp() {
        service = new TrainingServiceImpl();
        service.setTrainingDao(trainingDao);
    }

    @Test
    void create_assignsFirstIdWhenEmpty() {
        Training training = new Training();
        when(trainingDao.toList()).thenReturn(List.of());

        Training result = service.create(training);

        assertEquals(1, result.getTrainingId());
        verify(trainingDao).create(training);
    }

    @Test
    void create_idContinuesAfterHighestExisting() {
        Training existing = new Training();
        existing.setTrainingId(3);
        when(trainingDao.toList()).thenReturn(List.of(existing));

        Training result = service.create(new Training());

        assertEquals(4, result.getTrainingId());
    }

    @Test
    void create_whenNull_throwsAndDoesNotTouchDao() {
        assertThrows(IllegalArgumentException.class, () -> service.create(null));
        verifyNoInteractions(trainingDao);
    }

    @Test
    void select_returnsDaoResult() {
        Training training = new Training();
        when(trainingDao.search(1)).thenReturn(Optional.of(training));

        assertEquals(Optional.of(training), service.select(1));
    }

    @Test
    void selectAll_returnsDaoList() {
        List<Training> trainings = List.of(new Training());
        when(trainingDao.toList()).thenReturn(trainings);

        assertEquals(trainings, service.selectAll());
    }
}