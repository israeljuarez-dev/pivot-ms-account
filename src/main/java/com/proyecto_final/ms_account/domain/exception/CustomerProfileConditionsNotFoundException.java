package com.proyecto_final.ms_account.domain.exception;

import com.proyecto_final.ms_account.domain.model.ProfileCodeEnum;
import lombok.Getter;

/**
 * Se lanza cuando ms-catalog no tiene configuradas las condiciones del perfil del cliente.
 * Es un problema de datos maestros, no una culpa del cliente que pide la cuenta.
 */
@Getter
public class CustomerProfileConditionsNotFoundException extends RuntimeException {

    private final ProfileCodeEnum profileCode;

    public CustomerProfileConditionsNotFoundException(ProfileCodeEnum profileCode) {
        super("No conditions configured in catalog for profile " + profileCode);
        this.profileCode = profileCode;
    }
}