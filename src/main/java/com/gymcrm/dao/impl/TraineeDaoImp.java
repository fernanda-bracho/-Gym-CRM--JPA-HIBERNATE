package com.gymcrm.dao.impl;

import com.gymcrm.dao.TraineeDao;
import com.gymcrm.model.Trainee;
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
public class TraineeDaoImp implements TraineeDao {

    private static final Logger log = LoggerFactory.getLogger(TraineeDaoImp.class);

    private Map<Integer, Trainee> storage;

    @Autowired
    @Qualifier("traineeStorage")
    public void setStorage(Map<Integer, Trainee> storage) {
        this.storage = storage;
    }

    @Override
    public void create(Trainee trainee) {
        if (trainee == null || trainee.getUserId() == null) {
            log.error("Intento de crear un Trainee nulo o sin ID");
            throw new IllegalArgumentException("El Trainee y su ID no pueden ser nulos");
        }

        Integer id = trainee.getUserId();

        if (storage.containsKey(id)) {
            log.warn("Error al crear Trainee: ya existe un registro con el ID {}", id);
            throw new IllegalArgumentException("Ya existe un Trainee registrado con el ID: " + id);
        }

        storage.put(id, trainee);
        log.info("Trainee creado exitosamente con ID: {}", id);
    }

    @Override
    public void update(Trainee trainee) {
        if (trainee == null || trainee.getUserId() == null) {
            log.error("Intento de actualizar un Trainee nulo o sin ID");
            throw new IllegalArgumentException("El Trainee y su ID no pueden ser nulos");
        }

        Integer id = trainee.getUserId();

        if (!storage.containsKey(id)) {
            log.warn("Error al actualizar Trainee: no existe un registro con el ID {}", id);
            throw new IllegalArgumentException("No existe un Trainee con el ID: " + id);
        }

        storage.put(id, trainee);
        log.info("Trainee actualizado exitosamente con ID: {}", id);
    }

    @Override
    public void delete(int id) {
        if (!storage.containsKey(id)) {
            log.warn("Error al borrar Trainee: no existe un registro con el ID {}", id);
            throw new IllegalArgumentException("No existe un Trainee con el ID: " + id);
        }

        storage.remove(id);
        log.info("Trainee borrado exitosamente con ID: {}", id);
    }

    @Override
    public Optional<Trainee> search(int id) {
        log.debug("Buscando Trainee con ID: {}", id);

        Optional<Trainee> result = Optional.ofNullable(storage.get(id));

        result.ifPresentOrElse(
                t -> log.info("Trainee encontrado con ID {}: {} {} ({})",
                        id, t.getFirstName(), t.getLastName(), t.getUsername()),
                () -> log.info("No se encontró ningún Trainee con ID: {}", id)
        );

        return result;
    }

    @Override
    public List<Trainee> toList() {
        log.debug("Listando todos los Trainees ({} registros)", storage.size());
        return new ArrayList<>(storage.values());
    }
}
