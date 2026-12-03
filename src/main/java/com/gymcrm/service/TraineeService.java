package com.gymcrm.service;
import com.gymcrm.model.Trainee;
import com.gymcrm.model.Trainer;

import java.util.List;
import java.util.Set;

public interface TraineeService {

    /** Genera username y password y deja el perfil activo. */
    Trainee create(Trainee trainee);

    Trainee getByUsername(String username, String password);

    void changePassword(String username, String oldPassword, String newPassword);

    /** Actualiza nombre, apellido, fecha de nacimiento y dirección. El username no cambia. */
    Trainee update(String username, String password, Trainee changes);

    /** Activa si estaba inactivo y desactiva si estaba activo (no idempotente). */
    void toggleActive(String username, String password);

    /** Borrado físico del Trainee y, en cascada, de sus trainings. */
    void deleteByUsername(String username, String password);

    List<Trainer> getUnassignedActiveTrainers(String username, String password);

    /** Reemplaza la lista de trainers del Trainee por los usernames indicados. */
    Set<Trainer> updateTrainers(String username, String password, Set<String> trainerUsernames);
}