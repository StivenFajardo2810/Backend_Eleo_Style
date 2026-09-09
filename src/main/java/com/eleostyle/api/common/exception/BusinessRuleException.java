package com.eleostyle.api.common.exception;

/**
 * Excepción para violaciones de reglas de negocio específicas de Eleo Style.
 */
public class BusinessRuleException extends RuntimeException {

    public BusinessRuleException(String message) {
        super(message);
    }
}
