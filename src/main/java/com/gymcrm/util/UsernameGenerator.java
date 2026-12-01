package com.gymcrm.util;

import com.gymcrm.dao.TraineeDao;
import com.gymcrm.dao.TrainerDao;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.HashSet;
import java.util.Set;

@Component
public class UsernameGenerator {

    private TraineeDao traineeDao;
    private TrainerDao trainerDao;

    @Autowired
    public void setTraineeDao(TraineeDao traineeDao) {
        this.traineeDao = traineeDao;
    }

    @Autowired
    public void setTrainerDao(TrainerDao trainerDao) {
        this.trainerDao = trainerDao;
    }

    public String generate(String firstName, String lastName) {
        if (firstName == null || lastName == null) {
            throw new IllegalArgumentException("El nombre y el apellido no pueden ser nulos");
        }

        String base = firstName + "." + lastName;

        Set<String> taken = new HashSet<>();
        traineeDao.toList().forEach(t -> taken.add(t.getUsername()));
        trainerDao.toList().forEach(t -> taken.add(t.getUsername()));

        String username = base;
        int serial = 0;
        while (taken.contains(username)) {
            serial++;
            username = base + serial;
        }
        return username;
    }
}