package com.gymcrm.util;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import org.springframework.stereotype.Component;

import java.util.HashSet;
import java.util.Set;
import java.util.stream.Collectors;

@Component
public class EntityValidator {

    private final Validator validator;

    public EntityValidator(Validator validator) {
        this.validator = validator;
    }

    public void validate(Object target) {
        requireTarget(target);
        throwIfAny(validator.validate(target));
    }

    public void validateProperties(Object target, String... properties) {
        requireTarget(target);
        Set<ConstraintViolation<Object>> violations = new HashSet<>();
        for (String property : properties) {
            violations.addAll(validator.validateProperty(target, property));
        }
        throwIfAny(violations);
    }

    private void requireTarget(Object target) {
        if (target == null) {
            throw new IllegalArgumentException("Validation failed: object is required");
        }
    }

    private void throwIfAny(Set<ConstraintViolation<Object>> violations) {
        if (!violations.isEmpty()) {
            String message = violations.stream()
                    .map(v -> v.getPropertyPath() + " " + v.getMessage())
                    .sorted()
                    .collect(Collectors.joining(", "));
            throw new IllegalArgumentException("Validation failed: " + message);
        }
    }
}