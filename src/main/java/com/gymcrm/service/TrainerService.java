package com.gymcrm.service;

import com.gymcrm.model.Trainer;

import java.util.List;
import java.util.Optional;

public interface TrainerService {
    Trainer create(Trainer trainer);
    void update(Trainer trainer);
    Optional<Trainer> select(int id);
    List<Trainer> selectAll();
}