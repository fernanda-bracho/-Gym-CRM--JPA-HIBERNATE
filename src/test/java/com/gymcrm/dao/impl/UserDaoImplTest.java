package com.gymcrm.dao.impl;

import com.gymcrm.TestData;
import com.gymcrm.dao.TraineeDao;
import com.gymcrm.dao.TrainerDao;
import com.gymcrm.dao.TrainingTypeDao;
import com.gymcrm.dao.UserDao;
import com.gymcrm.model.Trainee;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
@Transactional
class UserDaoImplTest {

    @Autowired
    private UserDao userDao;
    @Autowired
    private TraineeDao traineeDao;
    @Autowired
    private TrainerDao trainerDao;
    @Autowired
    private TrainingTypeDao trainingTypeDao;

    @Test
    void findUsernamesStartingWith_returnsMatchesFromTraineesAndTrainers() {
        traineeDao.save(TestData.trainee("Juan", "Perez"));
        Trainee second = TestData.trainee("Juan", "Perez");
        second.getUser().setUsername("Juan.Perez1");
        traineeDao.save(second);
        trainerDao.save(TestData.trainer("Ana", "Lopez", trainingTypeDao.findByName("Yoga").orElseThrow()));

        Set<String> result = userDao.findUsernamesStartingWith("Juan.Perez");

        assertEquals(Set.of("Juan.Perez", "Juan.Perez1"), result);
    }

    @Test
    void findUsernamesStartingWith_whenNoneMatch_returnsEmptySet() {
        assertTrue(userDao.findUsernamesStartingWith("Nobody.Here").isEmpty());
    }
}