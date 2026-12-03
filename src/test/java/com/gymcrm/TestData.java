package com.gymcrm;

import com.gymcrm.model.Trainee;
import com.gymcrm.model.Trainer;
import com.gymcrm.model.Training;
import com.gymcrm.model.TrainingType;
import com.gymcrm.model.User;

import java.time.LocalDate;

public final class TestData {

    private TestData() {
    }

    public static User user(String firstName, String lastName) {
        User user = new User();
        user.setFirstName(firstName);
        user.setLastName(lastName);
        user.setUsername(firstName + "." + lastName);
        user.setPassword("abcdefghij");
        user.setActive(true);
        return user;
    }

    public static Trainee trainee(String firstName, String lastName) {
        Trainee trainee = new Trainee();
        trainee.setUser(user(firstName, lastName));
        return trainee;
    }

    public static Trainer trainer(String firstName, String lastName, TrainingType specialization) {
        Trainer trainer = new Trainer();
        trainer.setUser(user(firstName, lastName));
        trainer.setSpecialization(specialization);
        return trainer;
    }

    public static Training training(Trainee trainee, Trainer trainer, TrainingType type,
                                    String name, LocalDate date) {
        Training training = new Training();
        training.setTrainee(trainee);
        training.setTrainer(trainer);
        training.setTrainingType(type);
        training.setTrainingName(name);
        training.setTrainingDate(date);
        training.setTrainingDuration(60);
        return training;
    }
}