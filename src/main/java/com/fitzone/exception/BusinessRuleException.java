package com.fitzone.exception;

/** Thrown when the input is valid but a business rule forbids the operation. */
public class BusinessRuleException extends GymException {
    public BusinessRuleException(String message) {
        super(message);
    }
}
