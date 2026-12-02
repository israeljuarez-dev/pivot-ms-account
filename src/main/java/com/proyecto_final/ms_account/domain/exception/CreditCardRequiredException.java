package com.proyecto_final.ms_account.domain.exception;

import com.proyecto_final.ms_account.domain.model.ProfileCodeEnum;
import lombok.Getter;

/**
 * Se lanza cuando el perfil del cliente exige tener una tarjeta de crédito previa
 * con el banco y el cliente no la tiene.
 */
@Getter
public class CreditCardRequiredException extends RuntimeException {

    private final String customerId;
    private final ProfileCodeEnum profileCode;

    public CreditCardRequiredException(String customerId, ProfileCodeEnum profileCode) {
        super("Customer " + customerId + " needs an active credit card to open this account as profile "
                + profileCode);
        this.customerId = customerId;
        this.profileCode = profileCode;
    }
}
