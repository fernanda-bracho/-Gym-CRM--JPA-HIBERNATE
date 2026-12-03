package com.gymcrm.model;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
class EntityMappingTest {

    @PersistenceContext
    private EntityManager em;

    private User user(String firstName, String lastName) {
        User user = new User();
        user.setFirstName(firstName);
        user.setLastName(lastName);
        user.setUsername(firstName + "." + lastName);
        user.setPassword("abcdefghij");
        user.setActive(true);
        return user;
    }

    private TrainingType anyTrainingType() {
        return em.createQuery("select t from TrainingType t order by t.id", TrainingType.class)
                .getResultList().get(0);
    }

    private Trainee persistTrainee() {
        Trainee trainee = new Trainee();
        trainee.setUser(user("Juan", "Perez"));
        trainee.setDateOfBirth(LocalDate.of(1995, 3, 15));
        em.persist(trainee);
        return trainee;
    }

    private Trainer persistTrainer() {
        Trainer trainer = new Trainer();
        trainer.setUser(user("Ana", "Lopez"));
        trainer.setSpecialization(anyTrainingType());
        em.persist(trainer);
        return trainer;
    }

    @Test
    void trainingTypes_areSeededAtStartup() {
        List<TrainingType> types = em.createQuery("select t from TrainingType t", TrainingType.class)
                .getResultList();

        assertEquals(5, types.size());
    }

    @Test
    void persistTrainee_alsoPersistsItsUser() {
        Trainee trainee = persistTrainee();
        em.flush();

        assertNotNull(trainee.getId());
        assertNotNull(trainee.getUser().getId());
    }

    @Test
    void traineeAndTrainer_haveManyToManyRelation() {
        Trainee trainee = persistTrainee();
        Trainer trainer = persistTrainer();
        trainee.getTrainers().add(trainer);
        em.flush();
        em.clear();

        Trainee reloaded = em.find(Trainee.class, trainee.getId());

        assertEquals(1, reloaded.getTrainers().size());
    }

    @Test
    void deleteTrainee_removesItsTrainingsAndUser() {
        Trainee trainee = persistTrainee();
        Trainer trainer = persistTrainer();

        Training training = new Training();
        training.setTrainee(trainee);
        training.setTrainer(trainer);
        training.setTrainingName("Morning session");
        training.setTrainingType(anyTrainingType());
        training.setTrainingDate(LocalDate.of(2026, 12, 5));
        training.setTrainingDuration(60);
        em.persist(training);
        em.flush();
        em.clear();

        em.remove(em.find(Trainee.class, trainee.getId()));
        em.flush();
        em.clear();

        assertEquals(0L, em.createQuery("select count(t) from Training t", Long.class).getSingleResult());
        assertEquals(0L, em.createQuery("select count(u) from User u where u.username = 'Juan.Perez'", Long.class)
                .getSingleResult());
        assertNotNull(em.find(Trainer.class, trainer.getId()));
    }
}