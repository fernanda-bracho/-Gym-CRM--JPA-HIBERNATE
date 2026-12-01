package com.gymcrm.dao.impl;

import com.gymcrm.dao.TrainerDao;
import com.gymcrm.model.Trainee;
import com.gymcrm.model.Trainer;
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
public class TrainerDaoImp  implements TrainerDao {

    private static final Logger log = LoggerFactory.getLogger(TrainerDaoImp.class);

    private Map<Integer, Trainer> storage;

    @Autowired
    @Qualifier("trainerStorage")
    public void setStorage(Map<Integer, Trainer> storage) {
        this.storage = storage;
    }

    @Override
    public void create(Trainer trainer) {
        if (trainer == null || trainer.getUserId() == null) {
            log.error("Intento de crear un Trainer nulo o sin ID");
            throw new IllegalArgumentException("El Trainer y su ID no pueden ser nulos");
        }

        Integer id = trainer.getUserId();

        if (storage.containsKey(id)) {
            log.warn("Error al crear Trainer: ya existe un registro con el ID {}", id);
            throw new IllegalArgumentException("Ya existe un Trainer registrado con el ID: " + id);
        }

        storage.put(id, trainer);
        log.info("Trainer creado exitosamente con ID: {}", id);
    }

    @Override
    public void update(Trainer trainer) {
        if (trainer == null || trainer.getUserId() == null) {
            log.error("Intento de actualizar un Trainer nulo o sin ID");
            throw new IllegalArgumentException("El Trainer y su ID no pueden ser nulos");
        }

        Integer id = trainer.getUserId();

        if (!storage.containsKey(id)) {
            log.warn("Error al actualizar Trainer: no existe un registro con el ID {}", id);
            throw new IllegalArgumentException("No existe un Trainer con el ID: " + id);
        }

        storage.put(id, trainer);
        log.info("Trainer actualizado exitosamente con ID: {}", id);
    }

    @Override
    public Optional<Trainer> search(int id) {
        log.debug("Buscando Trainer con ID: {}", id);

        Optional<Trainer> result = Optional.ofNullable(storage.get(id));

        result.ifPresentOrElse(
                t -> log.info("Trainer encontrado con ID {}: {} {} ({})",
                        id, t.getFirstName(), t.getLastName(), t.getUsername()),
                () -> log.info("No se encontró ningún Trainer con ID: {}", id)
        );

        return result;
    }

    @Override
    public List<Trainer> toList() {
        log.debug("Listando todos los Trainer ({} registros)", storage.size());
        return new ArrayList<>(storage.values());
    }


}
