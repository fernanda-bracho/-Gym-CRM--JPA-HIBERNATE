package com.gymcrm.dao.impl;

import com.gymcrm.dao.UserDao;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Repository;

import java.util.HashSet;
import java.util.Set;

@Repository
public class UserDaoImpl implements UserDao {

    private static final Logger log = LoggerFactory.getLogger(UserDaoImpl.class);

    @PersistenceContext
    private EntityManager entityManager;

    @Override
    public Set<String> findUsernamesStartingWith(String prefix) {
        log.debug("Looking for usernames starting with the given prefix");
        return new HashSet<>(entityManager
                .createQuery("select u.username from User u where u.username like :prefix", String.class)
                .setParameter("prefix", prefix + "%")
                .getResultList());
    }
}