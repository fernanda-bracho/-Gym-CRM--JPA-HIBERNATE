package com.gymcrm.dao;

import com.gymcrm.model.Trainee;

import java.util.Optional;

public interface TraineeDao extends GenericDao<Trainee, Long> {

    Optional<Trainee> findByUsername(String username);
}