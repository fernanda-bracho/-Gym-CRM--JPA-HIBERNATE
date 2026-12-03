package com.gymcrm.service;

import com.gymcrm.model.Trainer;

public interface TrainerService {

    /** Genera username y password y deja el perfil activo. La especialización debe traer un id válido. */
    Trainer create(Trainer trainer);

    Trainer getByUsername(String username, String password);

    void changePassword(String username, String oldPassword, String newPassword);

    /** Actualiza nombre y apellido. La especialización es de solo lectura. */
    Trainer update(String username, String password, Trainer changes);

    void toggleActive(String username, String password);
}