package com.gymcrm.storage;

import com.gymcrm.model.Trainee;
import com.gymcrm.model.Trainer;
import com.gymcrm.model.Training;
import org.junit.jupiter.api.Test;
import org.springframework.core.io.ByteArrayResource;

import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class DataLoaderPostProcessorTest {

    private static final String VALID_JSON = """
            {
              "trainees": [
                { "userId": 1, "firstName": "Juan", "lastName": "Perez", "username": "Juan.Perez",
                  "password": "aB3dE5gH7j", "active": true, "specialization": "Cardio",
                  "dateOfBirth": "15/03/1995", "address": "Calle 1" }
              ],
              "trainers": [
                { "userId": 1, "firstName": "Ana", "lastName": "Lopez", "username": "Ana.Lopez",
                  "password": "xY6zW8vU1t", "active": true, "specialization": "Yoga" }
              ],
              "trainings": [
                { "trainingId": 1, "traineeId": 1, "trainerId": 1, "trainingName": "Yoga basico",
                  "trainingType": "Yoga", "trainingDate": "2026-12-05", "trainingDuration": 60 }
              ]
            }
            """;

    private DataLoaderProcessor processorWith(String json) {
        DataLoaderProcessor processor = new DataLoaderProcessor();
        processor.setDataFile(new ByteArrayResource(json.getBytes(StandardCharsets.UTF_8)));
        return processor;
    }

    @Test
    void loadsTraineesIntoTraineeStorage() {
        Map<Integer, Trainee> storage = new HashMap<>();

        Object result = processorWith(VALID_JSON).postProcessAfterInitialization(storage, "traineeStorage");

        assertSame(storage, result);
        assertEquals(1, storage.size());
        assertEquals("Juan", storage.get(1).getFirstName());
    }

    @Test
    void loadsTrainersIntoTrainerStorage() {
        Map<Integer, Trainer> storage = new HashMap<>();

        processorWith(VALID_JSON).postProcessAfterInitialization(storage, "trainerStorage");

        assertEquals(1, storage.size());
        assertEquals("Ana.Lopez", storage.get(1).getUsername());
    }

    @Test
    void loadsTrainingsIntoTrainingStorage() {
        Map<Integer, Training> storage = new HashMap<>();

        processorWith(VALID_JSON).postProcessAfterInitialization(storage, "trainingStorage");

        assertEquals(1, storage.size());
        assertEquals("Yoga basico", storage.get(1).getTrainingName());
        assertEquals(LocalDate.of(2026, 12, 5), storage.get(1).getTrainingDate());
        assertEquals(60, storage.get(1).getTrainingDuration());
    }

    @Test
    void ignoresOtherBeans() {
        Object other = new Object();

        Object result = processorWith(VALID_JSON).postProcessAfterInitialization(other, "somethingElse");

        assertSame(other, result);
    }

    @Test
    void whenListIsMissing_leavesStorageEmpty() {
        Map<Integer, Trainee> storage = new HashMap<>();

        processorWith("{}").postProcessAfterInitialization(storage, "traineeStorage");

        assertTrue(storage.isEmpty());
    }

    @Test
    void whenJsonIsInvalid_throwsIllegalStateException() {
        Map<Integer, Trainee> storage = new HashMap<>();
        DataLoaderProcessor processor = processorWith("esto no es json");

        assertThrows(IllegalStateException.class,
                () -> processor.postProcessAfterInitialization(storage, "traineeStorage"));
    }

    @Test
    void whenIdIsDuplicated_throwsIllegalStateException() {
        String json = """
                { "trainees": [
                    { "userId": 1, "firstName": "A", "lastName": "B" },
                    { "userId": 1, "firstName": "C", "lastName": "D" }
                ] }
                """;
        Map<Integer, Trainee> storage = new HashMap<>();
        DataLoaderProcessor processor = processorWith(json);

        assertThrows(IllegalStateException.class,
                () -> processor.postProcessAfterInitialization(storage, "traineeStorage"));
    }

    @Test
    void whenIdIsMissing_throwsIllegalStateException() {
        String json = """
                { "trainees": [ { "firstName": "A", "lastName": "B" } ] }
                """;
        Map<Integer, Trainee> storage = new HashMap<>();
        DataLoaderProcessor processor = processorWith(json);

        assertThrows(IllegalStateException.class,
                () -> processor.postProcessAfterInitialization(storage, "traineeStorage"));
    }
}