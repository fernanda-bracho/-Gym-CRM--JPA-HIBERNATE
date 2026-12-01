package com.gymcrm.service.impl;

import com.gymcrm.dao.TraineeDao;
import com.gymcrm.model.Trainee;
import com.gymcrm.service.TraineeService;
import com.gymcrm.util.PasswordGenerator;
import com.gymcrm.util.UsernameGenerator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class TraineeServiceImpl implements TraineeService {

    private static final Logger log = LoggerFactory.getLogger(TraineeServiceImpl.class);

    private TraineeDao traineeDao;
    private UsernameGenerator usernameGenerator;
    private PasswordGenerator passwordGenerator;

    @Autowired
    public void setTraineeDao(TraineeDao traineeDao) {
        this.traineeDao = traineeDao;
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
    public Trainee create(Trainee trainee) {
        if (trainee == null) {
            log.error("Intento de crear un Trainee nulo");
            throw new IllegalArgumentException("El Trainee no puede ser nulo");
        }

        trainee.setUserId(nextId());
        trainee.setUsername(usernameGenerator.generate(trainee.getFirstName(), trainee.getLastName()));
        trainee.setPassword(passwordGenerator.generate());
        trainee.setActive(true);

        traineeDao.create(trainee);
        log.info("Perfil de Trainee creado: ID {}, username {}", trainee.getUserId(), trainee.getUsername());
        return trainee;
    }

    @Override
    public void update(Trainee trainee) {
        traineeDao.update(trainee);
        log.info("Perfil de Trainee actualizado");
    }

    @Override
    public void delete(int id) {
        traineeDao.delete(id);
        log.info("Perfil de Trainee borrado: ID {}", id);
    }

    @Override
    public Optional<Trainee> select(int id) {
        log.debug("Consultando Trainee con ID {}", id);
        return traineeDao.search(id);
    }

    @Override
    public List<Trainee> selectAll() {
        log.debug("Consultando todos los Trainees");
        return traineeDao.toList();
    }

    private int nextId() {
        return traineeDao.toList().stream()
                .mapToInt(Trainee::getUserId)
                .max()
                .orElse(0) + 1;
    }
}