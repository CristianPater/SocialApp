package org.example.service.validator;

import java.util.Objects;

@FunctionalInterface
public interface Validator<T> {

    void validate(T entity);

    default Validator<T> andThen(Validator<T> other) {
        Objects.requireNonNull(other);
        return entity -> {
            validate(entity);        // this validator first
            other.validate(entity);  // then the next one
        };
    }
}