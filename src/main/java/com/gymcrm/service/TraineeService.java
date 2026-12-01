package com.gymcrm.service;

import com.gymcrm.model.Trainee;

import java.util.List;
import java.util.Optional;

public interface TraineeService {
    Trainee create(Trainee trainee);

    void update(Trainee trainee);

    void delete(int id);

    Optional<Trainee> select(int id);

    List<Trainee> selectAll();
}