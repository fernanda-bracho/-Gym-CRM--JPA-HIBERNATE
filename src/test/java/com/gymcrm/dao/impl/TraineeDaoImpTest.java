package com.gymcrm.dao.impl;

import com.gymcrm.model.Trainee;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class TraineeDaoImpTest {

    private Map<Integer, Trainee> storage;
    private TraineeDaoImp dao;

    @BeforeEach
    void setUp() {
        storage = new HashMap<>();
        dao = new TraineeDaoImp();
        dao.setStorage(storage);
    }

    private Trainee trainee(Integer id) {
        Trainee trainee = new Trainee();
        trainee.setUserId(id);
        trainee.setFirstName("Juan");
        trainee.setLastName("Perez");
        return trainee;
    }


    @Test
    void create_storesTraineeUnderItsId() {
        Trainee trainee = trainee(1);

        dao.create(trainee);

        assertSame(trainee, storage.get(1));
    }

    @Test
    void create_whenIdAlreadyExists_throwsAndKeepsOriginal() {
        Trainee original = trainee(1);
        dao.create(original);

        assertThrows(IllegalArgumentException.class, () -> dao.create(trainee(1)));
        assertSame(original, storage.get(1));
    }

    @Test
    void create_whenTraineeIsNull_throws() {
        assertThrows(IllegalArgumentException.class, () -> dao.create(null));
    }

    @Test
    void create_whenIdIsNull_throws() {
        assertThrows(IllegalArgumentException.class, () -> dao.create(trainee(null)));
    }


    @Test
    void update_replacesExistingTrainee() {
        dao.create(trainee(1));
        Trainee updated = trainee(1);
        updated.setFirstName("Carlos");

        dao.update(updated);

        assertSame(updated, storage.get(1));
    }

    @Test
    void update_whenIdDoesNotExist_throwsAndStoresNothing() {
        assertThrows(IllegalArgumentException.class, () -> dao.update(trainee(1)));
        assertTrue(storage.isEmpty());
    }

    @Test
    void update_whenTraineeIsNull_throws() {
        assertThrows(IllegalArgumentException.class, () -> dao.update(null));
    }


    @Test
    void delete_removesTrainee() {
        dao.create(trainee(1));

        dao.delete(1);

        assertFalse(storage.containsKey(1));
    }

    @Test
    void delete_whenIdDoesNotExist_throws() {
        assertThrows(IllegalArgumentException.class, () -> dao.delete(99));
    }


    @Test
    void search_whenExists_returnsTrainee() {
        Trainee trainee = trainee(1);
        dao.create(trainee);

        assertEquals(Optional.of(trainee), dao.search(1));
    }

    @Test
    void search_whenMissing_returnsEmpty() {
        assertTrue(dao.search(99).isEmpty());
    }


    @Test
    void toList_returnsAllTrainees() {
        dao.create(trainee(1));
        dao.create(trainee(2));

        assertEquals(2, dao.toList().size());
    }

    @Test
    void toList_whenEmpty_returnsEmptyList() {
        assertTrue(dao.toList().isEmpty());
    }

    @Test
    void toList_returnsCopy_soModifyingItDoesNotAffectStorage() {
        dao.create(trainee(1));

        dao.toList().clear();

        assertEquals(1, storage.size());
    }
}