package com.gymcrm.dao;

import com.gymcrm.model.Trainer;

import java.util.List;
import java.util.Optional;

public interface TrainerDao {

    public void create(Trainer t);
    public void update(Trainer t);
    public Optional<Trainer> search (int id);
    public List<Trainer> toList ();

}
