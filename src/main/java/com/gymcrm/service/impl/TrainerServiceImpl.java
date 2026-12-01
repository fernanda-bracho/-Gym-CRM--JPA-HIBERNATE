package com.gymcrm.service.impl;

import com.gymcrm.dao.TrainerDao;
import com.gymcrm.model.Trainer;
import com.gymcrm.service.TrainerService;
import com.gymcrm.util.PasswordGenerator;
import com.gymcrm.util.UsernameGenerator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class TrainerServiceImpl implements TrainerService {

    private static final Logger log = LoggerFactory.getLogger(TrainerServiceImpl.class);

    private TrainerDao trainerDao;
    private UsernameGenerator usernameGenerator;
    private PasswordGenerator passwordGenerator;

    @Autowired
    public void setTrainerDao(TrainerDao trainerDao) {
        this.trainerDao = trainerDao;
    }

    @Autowired
    public void setUsernameGenerator(UsernameGenerator usernameGenerator) {
        this.usernameGenerator = usernameGenerator;
    }

    @Autowired
    public void setPasswordGenerator(PasswordGenerator passwordGenerator) {
        this.passwordGenerator = passwordGenerator;
    }

    @Override
    public Trainer create(Trainer trainer) {
        if (trainer == null) {
            log.error("Intento de crear un Trainer nulo");
            throw new IllegalArgumentException("El Trainer no puede ser nulo");
        }

        trainer.setUserId(nextId());
        trainer.setUsername(usernameGenerator.generate(trainer.getFirstName(), trainer.getLastName()));
        trainer.setPassword(passwordGenerator.generate());
        trainer.setActive(true);

        trainerDao.create(trainer);
        log.info("Perfil de Trainer creado: ID {}, username {}", trainer.getUserId(), trainer.getUsername());
        return trainer;
    }

    @Override
    public void update(Trainer trainer) {
        trainerDao.update(trainer);
        log.info("Perfil de Trainer actualizado");
    }

    @Override
    public Optional<Trainer> select(int id) {
        log.debug("Consultando Trainer con ID {}", id);
        return trainerDao.search(id);
    }

    @Override
    public List<Trainer> selectAll() {
        log.debug("Consultando todos los Trainers");
        return trainerDao.toList();
    }

    private int nextId() {
        return trainerDao.toList().stream()
                .mapToInt(Trainer::getUserId)
                .max()
                .orElse(0) + 1;
    }
}