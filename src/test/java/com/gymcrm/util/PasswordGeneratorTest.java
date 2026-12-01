package com.gymcrm.util;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PasswordGeneratorTest {

    private final PasswordGenerator generator = new PasswordGenerator();

    @Test
    void generate_returnsTenCharacters() {
        assertEquals(10, generator.generate().length());
    }

    @Test
    void generate_containsOnlyAllowedCharacters() {
        assertTrue(generator.generate().matches("[A-Za-z0-9]{10}"));
    }

    @Test
    void generate_returnsDifferentValues() {
        assertNotEquals(generator.generate(), generator.generate());
    }
}