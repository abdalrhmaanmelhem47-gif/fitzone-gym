package com.fitzone.exception;

/** Thrown when an input value is outside its allowed format or range. */
public class ValidationException extends GymException {
    public ValidationException(String message) {
        super(message);
    }
}
