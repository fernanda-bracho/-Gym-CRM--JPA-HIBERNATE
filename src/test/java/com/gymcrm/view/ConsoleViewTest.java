package com.gymcrm.view;

import com.gymcrm.controller.GymFacade;
import com.gymcrm.model.Trainee;
import com.gymcrm.model.Trainer;
import com.gymcrm.model.Training;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ConsoleViewTest {

    @Mock
    private GymFacade facade;

    private InputStream originalIn;
    private PrintStream originalOut;
    private ByteArrayOutputStream out;

    @BeforeEach
    void setUp() {
        originalIn = System.in;
        originalOut = System.out;
        out = new ByteArrayOutputStream();
        System.setOut(new PrintStream(out, true, StandardCharsets.UTF_8));
    }

    @AfterEach
    void tearDown() {
        System.setIn(originalIn);
        System.setOut(originalOut);
    }

    // ---------- Helpers ----------

    /** Simula lo que el usuario teclea, una línea por argumento. */
    private ConsoleView viewWithInput(String... lines) {
        String input = String.join(System.lineSeparator(), lines) + System.lineSeparator();
        System.setIn(new ByteArrayInputStream(input.getBytes(StandardCharsets.UTF_8)));
        ConsoleView view = new ConsoleView();
        view.setFacade(facade);
        return view;
    }

    private String output() {
        return out.toString(StandardCharsets.UTF_8);
    }

    private Trainee trainee(int id, String firstName, String lastName) {
        Trainee trainee = new Trainee();
        trainee.setUserId(id);
        trainee.setFirstName(firstName);
        trainee.setLastName(lastName);
        trainee.setUsername(firstName + "." + lastName);
        trainee.setPassword("secret-password");
        return trainee;
    }

    private void stubTrainingCreation() {
        when(facade.selectTrainee(1)).thenReturn(Optional.of(trainee(1, "Juan", "Perez")));
        when(facade.selectTrainer(2)).thenReturn(Optional.of(new Trainer()));
        when(facade.createTraining(any(Training.class))).thenAnswer(invocation -> {
            Training training = invocation.getArgument(0);
            training.setTrainingId(7);
            return training;
        });
    }

    // ---------- Menú principal ----------

    @Test
    void run_whenUserChoosesExit_finishesWithoutCallingFacade() {
        viewWithInput("0").run();

        assertTrue(output().contains("Hasta luego"));
        verifyNoInteractions(facade);
    }

    @Test
    void run_whenMainOptionIsInvalid_asksAgainAndThenExits() {
        viewWithInput("9", "0").run();

        assertTrue(output().contains("Hasta luego"));
        verifyNoInteractions(facade);
    }

    @Test
    void run_whenSubmenuOptionIsInvalid_asksAgainAndGoesBack() {
        // Trainees -> opción inválida -> volver -> salir
        viewWithInput("1", "9", "0", "0").run();

        assertTrue(output().contains("Hasta luego"));
        verifyNoInteractions(facade);
    }

    // ---------- Trainees ----------

    @Test
    void listTrainees_whenEmpty_showsNoTraineesMessage() {
        // Trainees -> listar -> volver -> salir
        viewWithInput("1", "2", "0", "0").run();

        assertTrue(output().contains("No hay Trainees registrados."));
    }

    @Test
    void listTrainees_showsDataButNeverThePassword() {
        when(facade.selectAllTrainees()).thenReturn(List.of(trainee(1, "Juan", "Perez")));

        viewWithInput("1", "2", "0", "0").run();

        assertTrue(output().contains("Juan Perez"));
        assertTrue(output().contains("Juan.Perez"));
        assertFalse(output().contains("secret-password"));
    }

    @Test
    void createTrainee_sendsDataToFacadeAndShowsGeneratedCredentials() {
        when(facade.createTrainee(any(Trainee.class))).thenAnswer(invocation -> {
            Trainee trainee = invocation.getArgument(0);
            trainee.setUserId(1);
            trainee.setUsername("Juan.Perez");
            trainee.setPassword("abcdefghij");
            return trainee;
        });

        // Trainees -> crear -> nombre, apellido, nacimiento, dirección, especialización -> volver -> salir
        viewWithInput("1", "1", "Juan", "Perez", "", "", "", "0", "0").run();

        ArgumentCaptor<Trainee> captor = ArgumentCaptor.forClass(Trainee.class);
        verify(facade).createTrainee(captor.capture());
        assertEquals("Juan", captor.getValue().getFirstName());
        assertEquals("Perez", captor.getValue().getLastName());
        assertNull(captor.getValue().getDateOfBirth());
        assertTrue(output().contains("Trainee creado correctamente"));
        assertTrue(output().contains("Juan.Perez"));
        assertTrue(output().contains("abcdefghij"));
    }

    @Test
    void createTrainee_whenRequiredFieldIsBlank_asksAgain() {
        when(facade.createTrainee(any(Trainee.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // El primer nombre va vacío y el sistema debe volver a preguntarlo
        viewWithInput("1", "1", "", "Juan", "Perez", "", "", "", "0", "0").run();

        ArgumentCaptor<Trainee> captor = ArgumentCaptor.forClass(Trainee.class);
        verify(facade).createTrainee(captor.capture());
        assertEquals("Juan", captor.getValue().getFirstName());
        assertTrue(output().contains("obligatorio"));
    }

    @Test
    void createTrainee_whenFacadeThrows_showsErrorAndKeepsRunning() {
        when(facade.createTrainee(any(Trainee.class))).thenThrow(new IllegalArgumentException("boom"));

        viewWithInput("1", "1", "Juan", "Perez", "", "", "", "0", "0").run();

        assertTrue(output().contains("Error: boom"));
        assertTrue(output().contains("Hasta luego"));
    }

    @Test
    void findTrainee_whenExists_showsIt() {
        when(facade.selectTrainee(1)).thenReturn(Optional.of(trainee(1, "Juan", "Perez")));

        viewWithInput("1", "3", "1", "0", "0").run();

        assertTrue(output().contains("Juan Perez"));
    }

    @Test
    void findTrainee_whenMissing_showsNotFoundMessage() {
        viewWithInput("1", "3", "99", "0", "0").run();

        assertTrue(output().contains("No existe un Trainee con ID 99"));
    }

    @Test
    void findTrainee_whenIdIsNotANumber_asksAgain() {
        when(facade.selectTrainee(1)).thenReturn(Optional.of(trainee(1, "Juan", "Perez")));

        viewWithInput("1", "3", "abc", "1", "0", "0").run();

        verify(facade).selectTrainee(1);
    }

    @Test
    void updateTrainee_changesOnlyTheFieldsTheUserFills() {
        Trainee existing = trainee(1, "Juan", "Perez");
        when(facade.selectTrainee(1)).thenReturn(Optional.of(existing));

        // Trainees -> actualizar -> id 1 -> nombre nuevo, el resto vacío -> volver -> salir
        viewWithInput("1", "4", "1", "Carlos", "", "", "", "", "0", "0").run();

        verify(facade).updateTrainee(existing);
        assertEquals("Carlos", existing.getFirstName());
        assertEquals("Perez", existing.getLastName());
        assertTrue(output().contains("Trainee actualizado correctamente"));
    }

    @Test
    void updateTrainee_whenMissing_doesNotUpdate() {
        viewWithInput("1", "4", "99", "0", "0").run();

        verify(facade, never()).updateTrainee(any(Trainee.class));
        assertTrue(output().contains("No existe un Trainee con ID 99"));
    }

    @Test
    void deleteTrainee_callsFacadeAndConfirms() {
        viewWithInput("1", "5", "3", "0", "0").run();

        verify(facade).deleteTrainee(3);
        assertTrue(output().contains("Trainee borrado correctamente"));
    }

    @Test
    void deleteTrainee_whenFacadeThrows_showsError() {
        doThrow(new IllegalArgumentException("No existe")).when(facade).deleteTrainee(99);

        viewWithInput("1", "5", "99", "0", "0").run();

        assertTrue(output().contains("Error: No existe"));
    }

    // ---------- Trainers ----------

    @Test
    void createTrainer_sendsDataToFacadeAndShowsGeneratedCredentials() {
        when(facade.createTrainer(any(Trainer.class))).thenAnswer(invocation -> {
            Trainer trainer = invocation.getArgument(0);
            trainer.setUserId(1);
            trainer.setUsername("Ana.Lopez");
            trainer.setPassword("abcdefghij");
            return trainer;
        });

        // Trainers -> crear -> nombre, apellido, especialización -> volver -> salir
        viewWithInput("2", "1", "Ana", "Lopez", "Yoga", "0", "0").run();

        ArgumentCaptor<Trainer> captor = ArgumentCaptor.forClass(Trainer.class);
        verify(facade).createTrainer(captor.capture());
        assertEquals("Ana", captor.getValue().getFirstName());
        assertEquals("Yoga", captor.getValue().getSpecialization());
        assertTrue(output().contains("Trainer creado correctamente"));
        assertTrue(output().contains("Ana.Lopez"));
    }

    @Test
    void listTrainers_whenEmpty_showsNoTrainersMessage() {
        viewWithInput("2", "2", "0", "0").run();

        assertTrue(output().contains("No hay Trainers registrados."));
    }

    @Test
    void findTrainer_whenMissing_showsNotFoundMessage() {
        viewWithInput("2", "3", "99", "0", "0").run();

        assertTrue(output().contains("No existe un Trainer con ID 99"));
    }

    @Test
    void updateTrainer_changesOnlyTheFieldsTheUserFills() {
        Trainer existing = new Trainer();
        existing.setFirstName("Ana");
        existing.setLastName("Lopez");
        existing.setSpecialization("Yoga");
        when(facade.selectTrainer(1)).thenReturn(Optional.of(existing));

        // Trainers -> actualizar -> id 1 -> nombre y apellido vacíos, especialización nueva
        viewWithInput("2", "4", "1", "", "", "Pilates", "0", "0").run();

        verify(facade).updateTrainer(existing);
        assertEquals("Ana", existing.getFirstName());
        assertEquals("Pilates", existing.getSpecialization());
    }

    // ---------- Trainings ----------

    @Test
    void createTraining_sendsAllDataToFacade() {
        stubTrainingCreation();

        // Trainings -> crear -> trainee 1, trainer 2, nombre, tipo, fecha, duración
        viewWithInput("3", "1", "1", "2", "Morning cardio", "Cardio", "2026-12-05", "60", "0", "0").run();

        ArgumentCaptor<Training> captor = ArgumentCaptor.forClass(Training.class);
        verify(facade).createTraining(captor.capture());
        Training created = captor.getValue();
        assertEquals(1, created.getTraineeId());
        assertEquals(2, created.getTrainerId());
        assertEquals("Morning cardio", created.getTrainingName());
        assertEquals("Cardio", created.getTrainingType());
        assertEquals(LocalDate.of(2026, 12, 5), created.getTrainingDate());
        assertEquals(60, created.getTrainingDuration());
        assertTrue(output().contains("Training creado correctamente con ID 7"));
    }

    @Test
    void createTraining_whenTraineeDoesNotExist_doesNotCreate() {
        viewWithInput("3", "1", "99", "0", "0").run();

        verify(facade, never()).createTraining(any(Training.class));
        assertTrue(output().contains("No existe un Trainee con ID 99"));
    }

    @Test
    void createTraining_whenTrainerDoesNotExist_doesNotCreate() {
        when(facade.selectTrainee(1)).thenReturn(Optional.of(trainee(1, "Juan", "Perez")));

        viewWithInput("3", "1", "1", "99", "0", "0").run();

        verify(facade, never()).createTraining(any(Training.class));
        assertTrue(output().contains("No existe un Trainer con ID 99"));
    }

    @Test
    void createTraining_whenDateIsInvalid_asksAgain() {
        stubTrainingCreation();

        viewWithInput("3", "1", "1", "2", "Morning cardio", "Cardio", "not-a-date", "2026-12-05", "60", "0", "0").run();

        ArgumentCaptor<Training> captor = ArgumentCaptor.forClass(Training.class);
        verify(facade).createTraining(captor.capture());
        assertEquals(LocalDate.of(2026, 12, 5), captor.getValue().getTrainingDate());
        assertTrue(output().contains("yyyy-MM-dd"));
    }

    @Test
    void createTraining_whenDurationIsNotPositive_asksAgain() {
        stubTrainingCreation();

        viewWithInput("3", "1", "1", "2", "Morning cardio", "Cardio", "2026-12-05", "0", "30", "0", "0").run();

        ArgumentCaptor<Training> captor = ArgumentCaptor.forClass(Training.class);
        verify(facade).createTraining(captor.capture());
        assertEquals(30, captor.getValue().getTrainingDuration());
    }

    @Test
    void listTrainings_whenEmpty_showsNoTrainingsMessage() {
        viewWithInput("3", "2", "0", "0").run();

        assertTrue(output().contains("No hay Trainings registrados."));
    }

    @Test
    void findTraining_whenExists_showsIt() {
        Training training = new Training();
        training.setTrainingId(1);
        training.setTrainingName("Morning cardio");
        when(facade.selectTraining(1)).thenReturn(Optional.of(training));

        viewWithInput("3", "3", "1", "0", "0").run();

        assertTrue(output().contains("Morning cardio"));
    }
}