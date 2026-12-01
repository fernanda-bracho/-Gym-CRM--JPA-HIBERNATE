package com.gymcrm.dao;

import com.gymcrm.model.Trainee;

import java.util.List;
import java.util.Optional;

public interface TraineeDao {

    public void create(Trainee t);
    public void update(Trainee t);
    public void delete (int id);
    public Optional<Trainee> search (int id);
    public List <Trainee> toList ();

}
