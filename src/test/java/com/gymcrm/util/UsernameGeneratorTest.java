package com.gymcrm.util;

import com.gymcrm.dao.UserDao;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UsernameGeneratorTest {

    @Mock
    private UserDao userDao;
    @InjectMocks
    private UsernameGenerator generator;

    @Test
    void generate_whenNoneExists_returnsBaseUsername() {
        when(userDao.findUsernamesStartingWith("John.Smith")).thenReturn(Set.of());

        assertEquals("John.Smith", generator.generate("John", "Smith"));
    }

    @Test
    void generate_whenBaseExists_addsSerialOne() {
        when(userDao.findUsernamesStartingWith("John.Smith")).thenReturn(Set.of("John.Smith"));

        assertEquals("John.Smith1", generator.generate("John", "Smith"));
    }

    @Test
    void generate_whenSerialsExist_usesNextOne() {
        when(userDao.findUsernamesStartingWith("John.Smith"))
                .thenReturn(Set.of("John.Smith", "John.Smith1"));

        assertEquals("John.Smith2", generator.generate("John", "Smith"));
    }

    @Test
    void generate_whenThereIsAGap_fillsTheFirstFreeSerial() {
        when(userDao.findUsernamesStartingWith("John.Smith"))
                .thenReturn(Set.of("John.Smith", "John.Smith2"));

        assertEquals("John.Smith1", generator.generate("John", "Smith"));
    }
}