package com.gymcrm.dao;

import com.gymcrm.model.Training;

import java.util.List;
import java.util.Optional;

public interface TrainingDao {
    public void create(Training t);
    public Optional<Training> search (int id);
    public List<Training> toList ();

}
