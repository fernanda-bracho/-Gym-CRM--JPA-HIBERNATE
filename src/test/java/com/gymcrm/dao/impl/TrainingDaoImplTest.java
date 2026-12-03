package com.gymcrm.dao.impl;

import com.gymcrm.TestData;
import com.gymcrm.dao.TraineeDao;
import com.gymcrm.dao.TrainerDao;
import com.gymcrm.dao.TrainingDao;
import com.gymcrm.dao.TrainingTypeDao;
import com.gymcrm.model.Trainee;
import com.gymcrm.model.Trainer;
import com.gymcrm.model.Training;
import com.gymcrm.model.TrainingType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
class TrainingDaoImplTest {

    @Autowired
    private TraineeDao traineeDao;
    @Autowired
    private TrainerDao trainerDao;
    @Autowired
    private TrainingDao trainingDao;
    @Autowired
    private TrainingTypeDao trainingTypeDao;

    @BeforeEach
    void setUp() {
        TrainingType fitness = trainingTypeDao.findByName("Fitness").orElseThrow();
        TrainingType yoga = trainingTypeDao.findByName("Yoga").orElseThrow();

        Trainee juan = traineeDao.save(TestData.trainee("Juan", "Perez"));
        Trainer ana = trainerDao.save(TestData.trainer("Ana", "Lopez", yoga));
        Trainer luis = trainerDao.save(TestData.trainer("Luis", "Ramirez", fitness));

        trainingDao.save(TestData.training(juan, ana, yoga, "Yoga basics", LocalDate.of(2026, 12, 1)));
        trainingDao.save(TestData.training(juan, luis, fitness, "Cardio", LocalDate.of(2026, 12, 10)));
        trainingDao.save(TestData.training(juan, ana, yoga, "Yoga advanced", LocalDate.of(2026, 12, 20)));
    }

    // ---------- Trainee criteria ----------

    @Test
    void traineeCriteria_withoutFilters_returnsAllOrderedByDate() {
        List<Training> result = trainingDao.findByTraineeCriteria("Juan.Perez", null, null, null, null);

        assertEquals(3, result.size());
        assertEquals("Yoga basics", result.get(0).getTrainingName());
        assertEquals("Yoga advanced", result.get(2).getTrainingName());
    }

    @Test
    void traineeCriteria_withDateRange_returnsOnlyThoseInside() {
        List<Training> result = trainingDao.findByTraineeCriteria(
                "Juan.Perez", LocalDate.of(2026, 12, 5), LocalDate.of(2026, 12, 15), null, null);

        assertEquals(1, result.size());
        assertEquals("Cardio", result.get(0).getTrainingName());
    }

    @Test
    void traineeCriteria_withOnlyFromDate() {
        List<Training> result = trainingDao.findByTraineeCriteria(
                "Juan.Perez", LocalDate.of(2026, 12, 10), null, null, null);

        assertEquals(2, result.size());
    }

    @Test
    void traineeCriteria_withOnlyToDate() {
        List<Training> result = trainingDao.findByTraineeCriteria(
                "Juan.Perez", null, LocalDate.of(2026, 12, 10), null, null);

        assertEquals(2, result.size());
    }

    @Test
    void traineeCriteria_withTrainerFirstName_ignoresCase() {
        List<Training> result = trainingDao.findByTraineeCriteria("Juan.Perez", null, null, "ANA", null);

        assertEquals(2, result.size());
    }

    @Test
    void traineeCriteria_withTrainerLastName_ignoresCase() {
        List<Training> result = trainingDao.findByTraineeCriteria("Juan.Perez", null, null, "ramirez", null);

        assertEquals(1, result.size());
        assertEquals("Cardio", result.get(0).getTrainingName());
    }

    @Test
    void traineeCriteria_withTrainingType() {
        List<Training> result = trainingDao.findByTraineeCriteria("Juan.Perez", null, null, null, "Yoga");

        assertEquals(2, result.size());
    }

    @Test
    void traineeCriteria_withAllFiltersCombined() {
        List<Training> result = trainingDao.findByTraineeCriteria(
                "Juan.Perez", LocalDate.of(2026, 12, 15), null, "ana", "Yoga");

        assertEquals(1, result.size());
        assertEquals("Yoga advanced", result.get(0).getTrainingName());
    }

    @Test
    void traineeCriteria_whenUsernameDoesNotExist_returnsEmpty() {
        assertTrue(trainingDao.findByTraineeCriteria("Nobody.Here", null, null, null, null).isEmpty());
    }

    // ---------- Trainer criteria ----------

    @Test
    void trainerCriteria_withoutFilters_returnsAllOfThatTrainer() {
        List<Training> result = trainingDao.findByTrainerCriteria("Ana.Lopez", null, null, null);

        assertEquals(2, result.size());
    }

    @Test
    void trainerCriteria_withTraineeName_ignoresCase() {
        assertEquals(2, trainingDao.findByTrainerCriteria("Ana.Lopez", null, null, "JUAN").size());
        assertEquals(0, trainingDao.findByTrainerCriteria("Ana.Lopez", null, null, "nobody").size());
    }

    @Test
    void trainerCriteria_withDateRange() {
        List<Training> result = trainingDao.findByTrainerCriteria(
                "Ana.Lopez", LocalDate.of(2026, 12, 15), LocalDate.of(2026, 12, 31), null);

        assertEquals(1, result.size());
        assertEquals("Yoga advanced", result.get(0).getTrainingName());
    }
}
