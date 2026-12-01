package com.gymcrm.dao.impl;

import com.gymcrm.model.Training;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class TrainingDaoImpTest {

    private Map<Integer, Training> storage;
    private TrainingDaoImp dao;

    @BeforeEach
    void setUp() {
        storage = new HashMap<>();
        dao = new TrainingDaoImp();
        dao.setStorage(storage);
    }

    private Training training(Integer id) {
        Training training = new Training();
        training.setTrainingId(id);
        training.setTrainingName("Yoga basico");
        return training;
    }


    @Test
    void create_storesTrainingUnderItsId() {
        Training training = training(1);

        dao.create(training);

        assertSame(training, storage.get(1));
    }

    @Test
    void create_whenIdAlreadyExists_throwsAndKeepsOriginal() {
        Training original = training(1);
        dao.create(original);

        assertThrows(IllegalArgumentException.class, () -> dao.create(training(1)));
        assertSame(original, storage.get(1));
    }

    @Test
    void create_whenTrainingIsNull_throws() {
        assertThrows(IllegalArgumentException.class, () -> dao.create(null));
    }

    @Test
    void create_whenIdIsNull_throws() {
        assertThrows(IllegalArgumentException.class, () -> dao.create(training(null)));
    }


    @Test
    void search_whenExists_returnsTraining() {
        Training training = training(1);
        dao.create(training);

        assertEquals(Optional.of(training), dao.search(1));
    }

    @Test
    void search_whenMissing_returnsEmpty() {
        assertTrue(dao.search(99).isEmpty());
    }


    @Test
    void toList_returnsAllTrainings() {
        dao.create(training(1));
        dao.create(training(2));

        assertEquals(2, dao.toList().size());
    }

    @Test
    void toList_whenEmpty_returnsEmptyList() {
        assertTrue(dao.toList().isEmpty());
    }

    @Test
    void toList_returnsCopy_soModifyingItDoesNotAffectStorage() {
        dao.create(training(1));

        dao.toList().clear();

        assertEquals(1, storage.size());
    }
}