package com.proyecto_final.ms_account.application.port.out.client;

import io.reactivex.rxjava3.core.Single;

/**
 * Puerto de salida: consulta de créditos en ms-credit.
 */
public interface CreditClientPort {

    /**
     * Indica si el cliente ya tiene una tarjeta de crédito activa con el banco.
     *
     * @return true si tiene al menos una, o error CreditServiceUnavailableException si ms-credit no responde
     */
    Single<Boolean> hasActiveCreditCard(String customerId);
}
