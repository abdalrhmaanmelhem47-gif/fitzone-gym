package com.fitzone.exception;

/** Thrown when a requested record does not exist in the database. */
public class NotFoundException extends GymException {
    public NotFoundException(String message) {
        super(message);
    }
}
