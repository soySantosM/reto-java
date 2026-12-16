package com.banco.exception;

/** F3: se intenta un retiro mayor al saldo disponible. */
public class SaldoNoDisponibleException extends BusinessRuleException {

    public static final String MENSAJE = "Saldo no disponible";

    public SaldoNoDisponibleException() {
        super(MENSAJE);
    }
}
