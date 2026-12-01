package com.gymcrm.dao.impl;

import com.gymcrm.model.Trainer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class TrainerDaoImpTest {

    private Map<Integer, Trainer> storage;
    private TrainerDaoImp dao;

    @BeforeEach
    void setUp() {
        storage = new HashMap<>();
        dao = new TrainerDaoImp();
        dao.setStorage(storage);
    }

    private Trainer trainer(Integer id) {
        Trainer trainer = new Trainer();
        trainer.setUserId(id);
        trainer.setFirstName("Ana");
        trainer.setLastName("Lopez");
        return trainer;
    }


    @Test
    void create_storesTrainerUnderItsId() {
        Trainer trainer = trainer(1);

        dao.create(trainer);

        assertSame(trainer, storage.get(1));
    }

    @Test
    void create_whenIdAlreadyExists_throwsAndKeepsOriginal() {
        Trainer original = trainer(1);
        dao.create(original);

        assertThrows(IllegalArgumentException.class, () -> dao.create(trainer(1)));
        assertSame(original, storage.get(1));
    }

    @Test
    void create_whenTrainerIsNull_throws() {
        assertThrows(IllegalArgumentException.class, () -> dao.create(null));
    }

    @Test
    void create_whenIdIsNull_throws() {
        assertThrows(IllegalArgumentException.class, () -> dao.create(trainer(null)));
    }


    @Test
    void update_replacesExistingTrainer() {
        dao.create(trainer(1));
        Trainer updated = trainer(1);
        updated.setFirstName("Maria");

        dao.update(updated);

        assertSame(updated, storage.get(1));
    }

    @Test
    void update_whenIdDoesNotExist_throwsAndStoresNothing() {
        assertThrows(IllegalArgumentException.class, () -> dao.update(trainer(1)));
        assertTrue(storage.isEmpty());
    }

    @Test
    void update_whenTrainerIsNull_throws() {
        assertThrows(IllegalArgumentException.class, () -> dao.update(null));
    }


    @Test
    void search_whenExists_returnsTrainer() {
        Trainer trainer = trainer(1);
        dao.create(trainer);

        assertEquals(Optional.of(trainer), dao.search(1));
    }

    @Test
    void search_whenMissing_returnsEmpty() {
        assertTrue(dao.search(99).isEmpty());
    }


    @Test
    void toList_returnsAllTrainers() {
        dao.create(trainer(1));
        dao.create(trainer(2));

        assertEquals(2, dao.toList().size());
    }

    @Test
    void toList_whenEmpty_returnsEmptyList() {
        assertTrue(dao.toList().isEmpty());
    }

    @Test
    void toList_returnsCopy_soModifyingItDoesNotAffectStorage() {
        dao.create(trainer(1));

        dao.toList().clear();

        assertEquals(1, storage.size());
    }
}
