package com.proyecto_final.ms_account.domain.exception;

import lombok.Getter;

@Getter
public class CatalogServiceUnavailableException extends RuntimeException {

    private final String reason;

    public CatalogServiceUnavailableException(String reason) {
        super("Catalog service is unavailable: " + reason);
        this.reason = reason;
    }
}
