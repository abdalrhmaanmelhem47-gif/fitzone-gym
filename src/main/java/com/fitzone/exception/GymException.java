package com.fitzone.exception;

/** Base type for every error raised by the FitZone business layer. */
public abstract class GymException extends RuntimeException {
    protected GymException(String message) {
        super(message);
    }
}
