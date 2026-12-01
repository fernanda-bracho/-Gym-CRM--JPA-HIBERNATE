package com.gymcrm.service.impl;

import com.gymcrm.dao.TrainingDao;
import com.gymcrm.model.Training;
import com.gymcrm.service.TrainingService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class TrainingServiceImpl implements TrainingService {

    private static final Logger log = LoggerFactory.getLogger(TrainingServiceImpl.class);

    private TrainingDao trainingDao;

    @Autowired
    public void setTrainingDao(TrainingDao trainingDao) {
        this.trainingDao = trainingDao;
    }

    @Override
    public Training create(Training training) {
        if (training == null) {
            log.error("Intento de crear un Training nulo");
            throw new IllegalArgumentException("El Training no puede ser nulo");
        }

        training.setTrainingId(nextId());
        trainingDao.create(training);
        log.info("Training creado: ID {}", training.getTrainingId());
        return training;
    }

    @Override
    public Optional<Training> select(int id) {
        log.debug("Consultando Training con ID {}", id);
        return trainingDao.search(id);
    }

    @Override
    public List<Training> selectAll() {
        log.debug("Consultando todos los Training");
        return trainingDao.toList();
    }

    private int nextId() {
        return trainingDao.toList().stream()
                .mapToInt(Training::getTrainingId)
                .max()
                .orElse(0) + 1;
    }
}