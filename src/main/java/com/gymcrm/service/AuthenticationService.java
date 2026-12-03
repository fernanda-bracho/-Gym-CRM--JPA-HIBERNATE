package com.gymcrm.service;

import com.gymcrm.model.Trainee;
import com.gymcrm.model.Trainer;

public interface AuthenticationService {

    /** @throws SecurityException si el username o el password no coinciden. */
    Trainee authenticateTrainee(String username, String password);

    /** @throws SecurityException si el username o el password no coinciden. */
    Trainer authenticateTrainer(String username, String password);

    boolean matchesTrainee(String username, String password);

    boolean matchesTrainer(String username, String password);
}