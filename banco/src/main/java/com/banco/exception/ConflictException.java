package com.banco.exception;

/** Duplicados o conflictos con datos existentes -> HTTP 409. */
public class ConflictException extends RuntimeException {

    public ConflictException(String message) {
        super(message);
    }
}
