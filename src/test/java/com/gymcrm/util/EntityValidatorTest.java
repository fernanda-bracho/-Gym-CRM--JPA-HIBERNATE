package com.gymcrm.util;

import com.gymcrm.TestData;
import com.gymcrm.model.User;
import jakarta.validation.Validation;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class EntityValidatorTest {

    private final EntityValidator entityValidator =
            new EntityValidator(Validation.buildDefaultValidatorFactory().getValidator());

    @Test
    void validate_withValidUser_doesNotThrow() {
        assertDoesNotThrow(() -> entityValidator.validate(TestData.user("Juan", "Perez")));
    }

    @Test
    void validate_withEmptyUser_listsTheViolations() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> entityValidator.validate(new User()));

        assertTrue(ex.getMessage().contains("firstName"));
        assertTrue(ex.getMessage().contains("lastName"));
    }

    @Test
    void validate_withNull_throws() {
        assertThrows(IllegalArgumentException.class, () -> entityValidator.validate(null));
    }

    @Test
    void validateProperties_ignoresPropertiesNotRequested() {
        User user = new User();
        user.setFirstName("Juan");
        user.setLastName("Perez");

        assertDoesNotThrow(() -> entityValidator.validateProperties(user, "firstName", "lastName"));
    }

    @Test
    void validateProperties_withBlankProperty_throws() {
        User user = new User();
        user.setFirstName(" ");
        user.setLastName("Perez");

        assertThrows(IllegalArgumentException.class,
                () -> entityValidator.validateProperties(user, "firstName", "lastName"));
    }
}