package com.gymcrm.view;

import com.gymcrm.controller.GymFacade;
import com.gymcrm.model.Trainee;
import com.gymcrm.model.Trainer;
import com.gymcrm.model.Training;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Optional;
import java.util.Scanner;

@Component
public class ConsoleView {

    private final Scanner scanner = new Scanner(System.in);

    private GymFacade facade;

    @Autowired
    public void setFacade(GymFacade facade) {
        this.facade = facade;
    }


    public void run() {
        boolean running = true;
        while (running) {
            System.out.println("\n=== GYM CRM ===");
            System.out.println("1. Trainees");
            System.out.println("2. Trainers");
            System.out.println("3. Trainings");
            System.out.println("0. Salir");

            switch (readLine("Opción: ")) {
                case "1" -> traineeMenu();
                case "2" -> trainerMenu();
                case "3" -> trainingMenu();
                case "0" -> running = false;
                default -> System.out.println("Opción inválida.");
            }
        }
        System.out.println("¡Hasta luego!");
    }


    private void traineeMenu() {
        boolean back = false;
        while (!back) {
            System.out.println("\n--- TRAINEES ---");
            System.out.println("1. Crear");
            System.out.println("2. Listar");
            System.out.println("3. Buscar por ID");
            System.out.println("4. Actualizar");
            System.out.println("5. Borrar");
            System.out.println("0. Volver");

            switch (readLine("Opción: ")) {
                case "1" -> safely(this::createTrainee);
                case "2" -> safely(this::listTrainees);
                case "3" -> safely(this::findTrainee);
                case "4" -> safely(this::updateTrainee);
                case "5" -> safely(this::deleteTrainee);
                case "0" -> back = true;
                default -> System.out.println("Opción inválida.");
            }
        }
    }

    private void createTrainee() {
        Trainee trainee = new Trainee();
        trainee.setFirstName(readRequired("Nombre: "));
        trainee.setLastName(readRequired("Apellido: "));
        trainee.setDateOfBirth(readOptional("Fecha de nacimiento (opcional): "));
        trainee.setAddress(readOptional("Dirección (opcional): "));

        Trainee created = facade.createTrainee(trainee);
        System.out.println("\nTrainee creado correctamente:");
        System.out.println("  ID:       " + created.getUserId());
        System.out.println("  Username: " + created.getUsername());
        System.out.println("  Password: " + created.getPassword());
    }

    private void listTrainees() {
        List<Trainee> trainees = facade.selectAllTrainees();
        if (trainees.isEmpty()) {
            System.out.println("No hay Trainees registrados.");
            return;
        }
        trainees.forEach(this::printTrainee);
    }

    private void findTrainee() {
        int id = readInt("ID del Trainee: ");
        facade.selectTrainee(id).ifPresentOrElse(
                this::printTrainee,
                () -> System.out.println("No existe un Trainee con ID " + id));
    }

    private void updateTrainee() {
        int id = readInt("ID del Trainee a actualizar: ");
        Optional<Trainee> found = facade.selectTrainee(id);
        if (found.isEmpty()) {
            System.out.println("No existe un Trainee con ID " + id);
            return;
        }

        Trainee trainee = found.get();
        System.out.println("Deja vacío para conservar el valor actual.");

        String firstName = readOptional("Nombre [" + trainee.getFirstName() + "]: ");
        if (firstName != null) trainee.setFirstName(firstName);

        String lastName = readOptional("Apellido [" + trainee.getLastName() + "]: ");
        if (lastName != null) trainee.setLastName(lastName);

        String dateOfBirth = readOptional("Fecha de nacimiento [" + trainee.getDateOfBirth() + "]: ");
        if (dateOfBirth != null) trainee.setDateOfBirth(dateOfBirth);

        String address = readOptional("Dirección [" + trainee.getAddress() + "]: ");
        if (address != null) trainee.setAddress(address);


        facade.updateTrainee(trainee);
        System.out.println("Trainee actualizado correctamente.");
    }

    private void deleteTrainee() {
        int id = readInt("ID del Trainee a borrar: ");
        facade.deleteTrainee(id);
        System.out.println("Trainee borrado correctamente.");
    }

    private void printTrainee(Trainee t) {
        System.out.println("[" + t.getUserId() + "] " + t.getFirstName() + " " + t.getLastName()
                + " | usuario: " + t.getUsername()
                + " | activo: " + t.isActive()
                + " | nacimiento: " + t.getDateOfBirth()
                + " | dirección: " + t.getAddress());
    }


    private void trainerMenu() {
        boolean back = false;
        while (!back) {
            System.out.println("\n--- TRAINERS ---");
            System.out.println("1. Crear");
            System.out.println("2. Listar");
            System.out.println("3. Buscar por ID");
            System.out.println("4. Actualizar");
            System.out.println("0. Volver");

            switch (readLine("Opción: ")) {
                case "1" -> safely(this::createTrainer);
                case "2" -> safely(this::listTrainers);
                case "3" -> safely(this::findTrainer);
                case "4" -> safely(this::updateTrainer);
                case "0" -> back = true;
                default -> System.out.println("Opción inválida.");
            }
        }
    }

    private void createTrainer() {
        Trainer trainer = new Trainer();
        trainer.setFirstName(readRequired("Nombre: "));
        trainer.setLastName(readRequired("Apellido: "));
        trainer.setSpecialization(readRequired("Especialización: "));

        Trainer created = facade.createTrainer(trainer);
        System.out.println("\nTrainer creado correctamente:");
        System.out.println("  ID:       " + created.getUserId());
        System.out.println("  Username: " + created.getUsername());
        System.out.println("  Password: " + created.getPassword());
    }

    private void listTrainers() {
        List<Trainer> trainers = facade.selectAllTrainers();
        if (trainers.isEmpty()) {
            System.out.println("No hay Trainers registrados.");
            return;
        }
        trainers.forEach(this::printTrainer);
    }

    private void findTrainer() {
        int id = readInt("ID del Trainer: ");
        facade.selectTrainer(id).ifPresentOrElse(
                this::printTrainer,
                () -> System.out.println("No existe un Trainer con ID " + id));
    }

    private void updateTrainer() {
        int id = readInt("ID del Trainer a actualizar: ");
        Optional<Trainer> found = facade.selectTrainer(id);
        if (found.isEmpty()) {
            System.out.println("No existe un Trainer con ID " + id);
            return;
        }

        Trainer trainer = found.get();
        System.out.println("Deja vacío para conservar el valor actual.");

        String firstName = readOptional("Nombre [" + trainer.getFirstName() + "]: ");
        if (firstName != null) trainer.setFirstName(firstName);

        String lastName = readOptional("Apellido [" + trainer.getLastName() + "]: ");
        if (lastName != null) trainer.setLastName(lastName);

        String specialization = readOptional("Especialización [" + trainer.getSpecialization() + "]: ");
        if (specialization != null) trainer.setSpecialization(specialization);

        facade.updateTrainer(trainer);
        System.out.println("Trainer actualizado correctamente.");
    }

    private void printTrainer(Trainer t) {
        System.out.println("[" + t.getUserId() + "] " + t.getFirstName() + " " + t.getLastName()
                + " | usuario: " + t.getUsername()
                + " | activo: " + t.isActive()
                + " | especialización: " + t.getSpecialization());
    }


    private void trainingMenu() {
        boolean back = false;
        while (!back) {
            System.out.println("\n--- TRAININGS ---");
            System.out.println("1. Crear");
            System.out.println("2. Listar");
            System.out.println("3. Buscar por ID");
            System.out.println("0. Volver");

            switch (readLine("Opción: ")) {
                case "1" -> safely(this::createTraining);
                case "2" -> safely(this::listTrainings);
                case "3" -> safely(this::findTraining);
                case "0" -> back = true;
                default -> System.out.println("Opción inválida.");
            }
        }
    }

    private void createTraining() {
        int traineeId = readInt("ID del Trainee: ");
        if (facade.selectTrainee(traineeId).isEmpty()) {
            System.out.println("No existe un Trainee con ID " + traineeId);
            return;
        }

        int trainerId = readInt("ID del Trainer: ");
        if (facade.selectTrainer(trainerId).isEmpty()) {
            System.out.println("No existe un Trainer con ID " + trainerId);
            return;
        }

        Training training = new Training();
        training.setTraineeId(traineeId);
        training.setTrainerId(trainerId);
        training.setTrainingName(readRequired("Nombre del entrenamiento: "));
        training.setTrainingType(readRequired("Tipo de entrenamiento: "));
        training.setTrainingDate(readDate("Fecha (yyyy-MM-dd): "));
        training.setTrainingDuration(readPositiveInt("Duración en minutos: "));

        Training created = facade.createTraining(training);
        System.out.println("\nTraining creado correctamente con ID " + created.getTrainingId());
    }

    private void listTrainings() {
        List<Training> trainings = facade.selectAllTrainings();
        if (trainings.isEmpty()) {
            System.out.println("No hay Trainings registrados.");
            return;
        }
        trainings.forEach(this::printTraining);
    }

    private void findTraining() {
        int id = readInt("ID del Training: ");
        facade.selectTraining(id).ifPresentOrElse(
                this::printTraining,
                () -> System.out.println("No existe un Training con ID " + id));
    }

    private void printTraining(Training t) {
        System.out.println("[" + t.getTrainingId() + "] " + t.getTrainingName()
                + " | tipo: " + t.getTrainingType()
                + " | fecha: " + t.getTrainingDate()
                + " | duración: " + t.getTrainingDuration() + " min"
                + " | trainee: " + t.getTraineeId()
                + " | trainer: " + t.getTrainerId());
    }

    // ================= UTILIDADES DE ENTRADA =================

    private void safely(Runnable action) {
        try {
            action.run();
        } catch (IllegalArgumentException | IllegalStateException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private String readLine(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine().trim();
    }

    private String readRequired(String prompt) {
        while (true) {
            String value = readLine(prompt);
            if (!value.isEmpty()) {
                return value;
            }
            System.out.println("Este dato es obligatorio.");
        }
    }

    private String readOptional(String prompt) {
        String value = readLine(prompt);
        return value.isEmpty() ? null : value;
    }

    private int readInt(String prompt) {
        while (true) {
            try {
                return Integer.parseInt(readLine(prompt));
            } catch (NumberFormatException e) {
                System.out.println("Introduce un número entero válido.");
            }
        }
    }

    private int readPositiveInt(String prompt) {
        while (true) {
            int value = readInt(prompt);
            if (value > 0) {
                return value;
            }
            System.out.println("El número debe ser mayor que 0.");
        }
    }

    private LocalDate readDate(String prompt) {
        while (true) {
            try {
                return LocalDate.parse(readLine(prompt));
            } catch (DateTimeParseException e) {
                System.out.println("Fecha inválida. Usa el formato yyyy-MM-dd (por ejemplo, 2026-12-05).");
            }
        }
    }
}