package com.gymcrm.dao.impl;

import com.gymcrm.dao.TrainingDao;
import com.gymcrm.model.Training;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;


@Repository
public class TrainingDaoImp implements TrainingDao {
    private static final Logger log = LoggerFactory.getLogger(TrainingDaoImp.class);

    private Map<Integer, Training> storage;

    @Autowired
    @Qualifier("trainingStorage")
    public void setStorage(Map<Integer, Training> storage) {
        this.storage = storage;
    }

    @Override
    public void create(Training training) {
        if (training == null || training.getTrainingId() == null) {
            log.error("Intento de crear un Training nulo o sin ID");
            throw new IllegalArgumentException("El Training y su ID no pueden ser nulos");
        }

        Integer id = training.getTrainingId();

        if (storage.containsKey(id)) {
            log.warn("Error al crear Training: ya existe un registro con el ID {}", id);
            throw new IllegalArgumentException("Ya existe un Training registrado con el ID: " + id);
        }

        storage.put(id, training);
        log.info("Training creado exitosamente con ID: {}", id);
    }

    @Override
    public Optional<Training> search(int id) {
        log.debug("Buscando Training con ID: {}", id);

        Optional<Training> result = Optional.ofNullable(storage.get(id));

        result.ifPresentOrElse(
                t -> log.info("Trainee encontrado con ID {}: {} {} ({})",
                        id, t.getTrainingName(), t.getTrainingId(), t.getTrainingType()),
                () -> log.info("No se encontró ningún Training con ID: {}", id)
        );

        return result;
    }

    @Override
    public List<Training> toList() {
        log.debug("Listando todos los Training ({} registros)", storage.size());
        return new ArrayList<>(storage.values());
    }



}
