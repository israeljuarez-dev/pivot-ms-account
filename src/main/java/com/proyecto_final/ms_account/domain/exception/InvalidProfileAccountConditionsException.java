package com.proyecto_final.ms_account.domain.exception;

import com.proyecto_final.ms_account.domain.model.ProfileCodeEnum;
import lombok.Getter;

/**
 * Se lanza cuando la condición propia del perfil (promedio diario mínimo en VIP,
 * o exoneración de comisión en PYME) no se cumple.
 */
@Getter
public class InvalidProfileAccountConditionsException extends RuntimeException {

    private final ProfileCodeEnum profileCode;

    public InvalidProfileAccountConditionsException(ProfileCodeEnum profileCode, String reason) {
        super("Account conditions invalid for profile " + profileCode + ": " + reason);
        this.profileCode = profileCode;
    }
}
