package com.gymcrm.dao.impl;

import com.gymcrm.dao.TrainingTypeDao;
import com.gymcrm.model.TrainingType;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
class TrainingTypeDaoImplTest {

    @Autowired
    private TrainingTypeDao trainingTypeDao;

    @Test
    void findAll_returnsTheFiveSeededTypes() {
        assertEquals(5, trainingTypeDao.findAll().size());
    }

    @Test
    void findByName_whenExists_returnsIt() {
        assertEquals("Yoga", trainingTypeDao.findByName("Yoga").orElseThrow().getName());
    }

    @Test
    void findByName_whenMissing_returnsEmpty() {
        assertTrue(trainingTypeDao.findByName("Boxing").isEmpty());
    }

    @Test
    void findById_returnsTheSameTypeFoundByName() {
        TrainingType yoga = trainingTypeDao.findByName("Yoga").orElseThrow();

        assertEquals(yoga.getId(), trainingTypeDao.findById(yoga.getId()).orElseThrow().getId());
    }

    @Test
    void findById_whenMissing_returnsEmpty() {
        assertTrue(trainingTypeDao.findById(999_999L).isEmpty());
    }
}