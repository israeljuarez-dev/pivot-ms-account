package com.proyecto_final.ms_account.domain.exception;

import lombok.Getter;

@Getter
public class CreditServiceUnavailableException extends RuntimeException {

    private final String reason;

    public CreditServiceUnavailableException(String reason) {
        super("Credit service is unavailable: " + reason);
        this.reason = reason;
    }
}