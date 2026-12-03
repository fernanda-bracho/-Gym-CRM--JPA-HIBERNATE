package com.gymcrm.dao;

import java.util.Set;

public interface UserDao {

    Set<String> findUsernamesStartingWith(String prefix);
}