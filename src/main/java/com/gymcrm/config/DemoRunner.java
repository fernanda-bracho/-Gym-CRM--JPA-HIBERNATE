package com.gymcrm.config;
import com.gymcrm.dao.TrainingTypeDao;
import com.gymcrm.model.Trainee;
import com.gymcrm.model.Trainer;
import com.gymcrm.model.Training;
import com.gymcrm.model.User;
import com.gymcrm.service.TraineeService;
import com.gymcrm.service.TrainerService;
import com.gymcrm.service.TrainingService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;

@Component
@Profile("demo")
public class DemoRunner implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DemoRunner.class);

    private final TraineeService traineeService;
    private final TrainerService trainerService;
    private final TrainingService trainingService;
    private final TrainingTypeDao trainingTypeDao;

    public DemoRunner(TraineeService traineeService, TrainerService trainerService,
                      TrainingService trainingService, TrainingTypeDao trainingTypeDao) {
        this.traineeService = traineeService;
        this.trainerService = trainerService;
        this.trainingService = trainingService;
        this.trainingTypeDao = trainingTypeDao;
    }

    @Override
    public void run(String... args) {
        Trainee trainee = traineeService.create(newTrainee("Juan", "Perez"));
        Trainer ana = trainerService.create(newTrainer("Ana", "Lopez", "Yoga"));
        Trainer luis = trainerService.create(newTrainer("Luis", "Ramirez", "Fitness"));

        String traineeUser = trainee.getUser().getUsername();
        String traineePass = trainee.getUser().getPassword();
        String anaUser = ana.getUser().getUsername();

        log.info("DEMO - Profiles created: {}, {}, {}", traineeUser, anaUser, luis.getUser().getUsername());

        trainingService.addTraining(traineeUser, traineePass, traineeUser, anaUser,
                "Yoga basics", LocalDate.now().plusDays(3), 60);

        List<Training> trainings = trainingService.getTraineeTrainings(
                traineeUser, traineePass, null, null, null, null);
        log.info("DEMO - {} has {} training(s)", traineeUser, trainings.size());

        log.info("DEMO - Unassigned active trainers: {}",
                traineeService.getUnassignedActiveTrainers(traineeUser, traineePass).size());
        traineeService.updateTrainers(traineeUser, traineePass, Set.of(anaUser));
        log.info("DEMO - Unassigned active trainers after assigning one: {}",
                traineeService.getUnassignedActiveTrainers(traineeUser, traineePass).size());

        traineeService.toggleActive(traineeUser, traineePass);
        log.info("DEMO - Trainee deactivated");

        traineeService.deleteByUsername(traineeUser, traineePass);
        log.info("DEMO - Trainee deleted together with its trainings");
    }

    private Trainee newTrainee(String firstName, String lastName) {
        Trainee trainee = new Trainee();
        trainee.setUser(newUser(firstName, lastName));
        return trainee;
    }

    private Trainer newTrainer(String firstName, String lastName, String specialization) {
        Trainer trainer = new Trainer();
        trainer.setUser(newUser(firstName, lastName));
        trainer.setSpecialization(trainingTypeDao.findByName(specialization).orElseThrow());
        return trainer;
    }

    private User newUser(String firstName, String lastName) {
        User user = new User();
        user.setFirstName(firstName);
        user.setLastName(lastName);
        return user;
    }
}