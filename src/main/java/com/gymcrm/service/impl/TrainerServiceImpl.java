package com.gymcrm.service.impl;

import com.gymcrm.dao.TrainerDao;
import com.gymcrm.dao.TrainingTypeDao;
import com.gymcrm.model.Trainer;
import com.gymcrm.model.TrainingType;
import com.gymcrm.service.AuthenticationService;
import com.gymcrm.service.TrainerService;
import org.hibernate.Hibernate;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@Transactional
public class TrainerServiceImpl implements TrainerService {

    private static final Logger log = LoggerFactory.getLogger(TrainerServiceImpl.class);

    private final TrainerDao trainerDao;
    private final TrainingTypeDao trainingTypeDao;
    private final AuthenticationService authenticationService;
    private final UserAccountSupport accountSupport;

    public TrainerServiceImpl(TrainerDao trainerDao, TrainingTypeDao trainingTypeDao,
                              AuthenticationService authenticationService, UserAccountSupport accountSupport) {
        this.trainerDao = trainerDao;
        this.trainingTypeDao = trainingTypeDao;
        this.authenticationService = authenticationService;
        this.accountSupport = accountSupport;
    }

    @Override
    public Trainer create(Trainer trainer) {
        if (trainer == null) {
            throw new IllegalArgumentException("Trainer data is required");
        }
        TrainingType specialization = Optional.ofNullable(trainer.getSpecialization())
                .map(TrainingType::getId)
                .flatMap(trainingTypeDao::findById)
                .orElseThrow(() -> new IllegalArgumentException("Specialization is required and must exist"));
        accountSupport.initializeNewUser(trainer.getUser());
        trainer.setSpecialization(specialization);
        Trainer saved = trainerDao.save(trainer);
        log.info("Trainer profile created: {}", saved.getUser().getUsername());
        return saved;
    }

    @Override
    @Transactional(readOnly = true)
    public Trainer getByUsername(String username, String password) {
        Trainer trainer = authenticationService.authenticateTrainer(username, password);
        Hibernate.initialize(trainer.getTrainees());
        return trainer;
    }

    @Override
    public void changePassword(String username, String oldPassword, String newPassword) {
        Trainer trainer = authenticationService.authenticateTrainer(username, oldPassword);
        accountSupport.changePassword(trainer.getUser(), newPassword);
        trainerDao.update(trainer);
        log.info("Password changed for Trainer {}", username);
    }

    @Override
    public Trainer update(String username, String password, Trainer changes) {
        Trainer trainer = authenticationService.authenticateTrainer(username, password);
        if (changes == null) {
            throw new IllegalArgumentException("Trainer data is required");
        }
        accountSupport.updateNames(trainer.getUser(), changes.getUser());
        Trainer updated = trainerDao.update(trainer);
        Hibernate.initialize(updated.getTrainees());
        log.info("Trainer profile updated: {}", username);
        return updated;
    }

    @Override
    public void toggleActive(String username, String password) {
        Trainer trainer = authenticationService.authenticateTrainer(username, password);
        accountSupport.toggleActive(trainer.getUser());
        trainerDao.update(trainer);
        log.info("Trainer {} is now {}", username, trainer.getUser().isActive() ? "active" : "inactive");
    }
}