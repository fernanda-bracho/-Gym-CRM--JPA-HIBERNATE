package com.gymcrm.storage;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.gymcrm.model.Trainee;
import com.gymcrm.model.Trainer;
import com.gymcrm.model.Training;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeansException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.beans.factory.config.BeanPostProcessor;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import java.util.Map;

@Component
public class DataLoaderProcessor implements BeanPostProcessor {

    private static final Logger log = LoggerFactory.getLogger(DataLoaderProcessor.class);

    private final ObjectMapper objectMapper = new ObjectMapper().registerModule(new JavaTimeModule());

    private Resource dataFile;
    private DataGym data;

    @Value("${app.data.file}")
    public void setDataFile(Resource dataFile) {
        this.dataFile = dataFile;
    }

    @Override
    @SuppressWarnings("unchecked")
    public Object postProcessAfterInitialization(Object bean, String beanName) throws BeansException {
        switch (beanName) {
            case "traineeStorage" -> loadTrainees((Map<Integer, Trainee>) bean);
            case "trainerStorage" -> loadTrainers((Map<Integer, Trainer>) bean);
            case "trainingStorage" -> loadTrainings((Map<Integer, Training>) bean);
            default -> { }
        }
        return bean;
    }


    private DataGym loadData() {
        if (data == null) {
            try (InputStream in = dataFile.getInputStream()) {
                data = objectMapper.readValue(in, DataGym.class);
                log.info("Archivo de datos leído: {}", dataFile.getFilename());
            } catch (IOException e) {
                log.error("No se pudo leer el archivo de datos: {}", dataFile, e);
                throw new IllegalStateException("No se pudo cargar el archivo de datos: " + dataFile, e);
            }
        }
        return data;
    }


    private void loadTrainees(Map<Integer, Trainee> storage) {
        List<DataGym.TraineeRecord> records = loadData().trainees();
        if (records == null) {
            log.warn("El archivo de datos no contiene la lista 'trainees'");
            return;
        }

        for (DataGym.TraineeRecord r : records) {
            Trainee trainee = new Trainee();
            trainee.setUserId(r.userId());
            trainee.setFirstName(r.firstName());
            trainee.setLastName(r.lastName());
            trainee.setUsername(r.username());
            trainee.setPassword(r.password());
            trainee.setActive(r.active());
            trainee.setDateOfBirth(r.dateOfBirth());
            trainee.setAddress(r.address());
            put(storage, r.userId(), trainee, "Trainee");
        }
        log.info("Cargados {} Trainees", storage.size());
    }

    private void loadTrainers(Map<Integer, Trainer> storage) {
        List<DataGym.TrainerRecord> records = loadData().trainers();
        if (records == null) {
            log.warn("El archivo de datos no contiene la lista 'trainers'");
            return;
        }

        for (DataGym.TrainerRecord r : records) {
            Trainer trainer = new Trainer();
            trainer.setUserId(r.userId());
            trainer.setFirstName(r.firstName());
            trainer.setLastName(r.lastName());
            trainer.setUsername(r.username());
            trainer.setPassword(r.password());
            trainer.setActive(r.active());
            trainer.setSpecialization(r.specialization());
            put(storage, r.userId(), trainer, "Trainer");
        }
        log.info("Cargados {} Trainers", storage.size());
    }

    private void loadTrainings(Map<Integer, Training> storage) {
        List<DataGym.TrainingRecord> records = loadData().trainings();
        if (records == null) {
            log.warn("El archivo de datos no contiene la lista 'trainings'");
            return;
        }

        for (DataGym.TrainingRecord r : records) {
            Training training = new Training();
            training.setTrainingId(r.trainingId());
            training.setTraineeId(r.traineeId());
            training.setTrainerId(r.trainerId());
            training.setTrainingName(r.trainingName());
            training.setTrainingType(r.trainingType());
            training.setTrainingDate(r.trainingDate());
            training.setTrainingDuration(r.trainingDuration());
            put(storage, r.trainingId(), training, "Training");
        }
        log.info("Cargados {} Trainings", storage.size());
    }


    private <T> void put(Map<Integer, T> storage, Integer id, T entity, String type) {
        if (id == null) {
            log.error("Registro de {} sin ID en el archivo de datos", type);
            throw new IllegalStateException("Registro de " + type + " sin ID en el archivo de datos");
        }
        if (storage.putIfAbsent(id, entity) != null) {
            log.error("ID duplicado {} para {} en el archivo de datos", id, type);
            throw new IllegalStateException("ID duplicado para " + type + ": " + id);
        }
    }
}