package com.gymcrm.dao.impl;

import com.gymcrm.dao.TraineeDao;
import com.gymcrm.model.Trainee;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class TraineeDaoImpl extends AbstractDao<Trainee, Long> implements TraineeDao {

    public TraineeDaoImpl() {
        super(Trainee.class);
    }

    @Override
    public Optional<Trainee> findByUsername(String username) {
        log.debug("Looking for Trainee by username");
        List<Trainee> result = entityManager
                .createQuery("select t from Trainee t where t.user.username = :username", Trainee.class)
                .setParameter("username", username)
                .getResultList();
        return result.stream().findFirst();
    }
}