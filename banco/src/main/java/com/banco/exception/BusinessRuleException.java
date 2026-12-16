package com.banco.exception;

/** Regla de negocio incumplida -> HTTP 400. */
public class BusinessRuleException extends RuntimeException {

    public BusinessRuleException(String message) {
        super(message);
    }
}
