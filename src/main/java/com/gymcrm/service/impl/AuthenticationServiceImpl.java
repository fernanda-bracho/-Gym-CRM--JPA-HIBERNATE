package com.gymcrm.service.impl;

import com.gymcrm.dao.TraineeDao;
import com.gymcrm.dao.TrainerDao;
import com.gymcrm.model.Trainee;
import com.gymcrm.model.Trainer;
import com.gymcrm.model.User;
import com.gymcrm.service.AuthenticationService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class AuthenticationServiceImpl implements AuthenticationService {

    private static final Logger log = LoggerFactory.getLogger(AuthenticationServiceImpl.class);
    private static final String INVALID_CREDENTIALS = "Invalid username or password";

    private final TraineeDao traineeDao;
    private final TrainerDao trainerDao;

    public AuthenticationServiceImpl(TraineeDao traineeDao, TrainerDao trainerDao) {
        this.traineeDao = traineeDao;
        this.trainerDao = trainerDao;
    }

    @Override
    public Trainee authenticateTrainee(String username, String password) {
        return traineeDao.findByUsername(username)
                .filter(trainee -> passwordMatches(trainee.getUser(), password))
                .orElseThrow(() -> {
                    log.warn("Failed Trainee authentication attempt");
                    return new SecurityException(INVALID_CREDENTIALS);
                });
    }

    @Override
    public Trainer authenticateTrainer(String username, String password) {
        return trainerDao.findByUsername(username)
                .filter(trainer -> passwordMatches(trainer.getUser(), password))
                .orElseThrow(() -> {
                    log.warn("Failed Trainer authentication attempt");
                    return new SecurityException(INVALID_CREDENTIALS);
                });
    }

    @Override
    public boolean matchesTrainee(String username, String password) {
        return traineeDao.findByUsername(username)
                .filter(trainee -> passwordMatches(trainee.getUser(), password))
                .isPresent();
    }

    @Override
    public boolean matchesTrainer(String username, String password) {
        return trainerDao.findByUsername(username)
                .filter(trainer -> passwordMatches(trainer.getUser(), password))
                .isPresent();
    }

    private boolean passwordMatches(User user, String password) {
        return password != null && password.equals(user.getPassword());
    }
}