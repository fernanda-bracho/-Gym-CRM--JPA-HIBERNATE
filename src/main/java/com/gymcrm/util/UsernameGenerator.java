package com.gymcrm.util;

import com.gymcrm.dao.UserDao;
import org.springframework.stereotype.Component;

import java.util.Set;

@Component
public class UsernameGenerator {

    private final UserDao userDao;

    public UsernameGenerator(UserDao userDao) {
        this.userDao = userDao;
    }

    public String generate(String firstName, String lastName) {
        String base = firstName + "." + lastName;
        Set<String> existing = userDao.findUsernamesStartingWith(base);
        if (!existing.contains(base)) {
            return base;
        }
        int serial = 1;
        while (existing.contains(base + serial)) {
            serial++;
        }
        return base + serial;
    }
}