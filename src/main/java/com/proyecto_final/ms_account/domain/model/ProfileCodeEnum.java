package com.proyecto_final.ms_account.domain.model;

/**
 * Copia local del perfil comercial del cliente (dato que vive en ms-customer).
 * VIP y PYME activan condiciones especiales al abrir ciertas cuentas.
 */
public enum ProfileCodeEnum {
    STANDARD,
    VIP,
    PYME
}
