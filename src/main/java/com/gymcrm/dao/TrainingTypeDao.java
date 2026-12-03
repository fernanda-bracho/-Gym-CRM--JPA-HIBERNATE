package com.gymcrm.dao;

import com.gymcrm.model.TrainingType;

import java.util.List;
import java.util.Optional;

public interface TrainingTypeDao {

    List<TrainingType> findAll();

    Optional<TrainingType> findById(Long id);

    Optional<TrainingType> findByName(String name);
}