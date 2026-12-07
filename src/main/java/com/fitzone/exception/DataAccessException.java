package com.fitzone.exception;

/** Wraps low-level SQL errors so the service layer stays free of JDBC types. */
public class DataAccessException extends RuntimeException {
    public DataAccessException(String message, Throwable cause) {
        super(message, cause);
    }
}
