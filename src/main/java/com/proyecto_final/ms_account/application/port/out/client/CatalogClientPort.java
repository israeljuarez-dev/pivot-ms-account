package com.proyecto_final.ms_account.application.port.out.client;

import com.proyecto_final.ms_account.application.port.out.dto.ProfileConditionsDto;
import com.proyecto_final.ms_account.domain.model.CustomerTypeEnum;
import com.proyecto_final.ms_account.domain.model.ProfileCodeEnum;
import io.reactivex.rxjava3.core.Single;

/**
 * Puerto de salida: consulta de condiciones de perfil en ms-catalog.
 */
public interface CatalogClientPort {

    /**
     * Obtiene las condiciones configuradas para un perfil.
     *
     * @return las condiciones, o error CustomerProfileConditionsNotFoundException si no hay
     * un perfil configurado, o CatalogServiceUnavailableException si ms-catalog no responde
     */
    Single<ProfileConditionsDto> findProfileConditions(ProfileCodeEnum profileCode, CustomerTypeEnum customerType);
}
