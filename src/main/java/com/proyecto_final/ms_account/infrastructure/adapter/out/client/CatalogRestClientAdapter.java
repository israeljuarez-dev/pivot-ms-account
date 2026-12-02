package com.proyecto_final.ms_account.infrastructure.adapter.out.client;

import com.proyecto_final.ms_account.application.port.out.client.CatalogClientPort;
import com.proyecto_final.ms_account.application.port.out.dto.ProfileConditionsDto;
import com.proyecto_final.ms_account.domain.exception.CatalogServiceUnavailableException;
import com.proyecto_final.ms_account.domain.exception.CustomerProfileConditionsNotFoundException;
import com.proyecto_final.ms_account.domain.model.CustomerTypeEnum;
import com.proyecto_final.ms_account.domain.model.ProfileCodeEnum;
import com.proyecto_final.ms_account.infrastructure.adapter.out.client.dto.CatalogClientResponseDto;
import io.github.resilience4j.circuitbreaker.CallNotPermittedException;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.ratelimiter.annotation.RateLimiter;
import io.github.resilience4j.timelimiter.annotation.TimeLimiter;
import io.reactivex.rxjava3.core.Single;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientRequestException;
import reactor.core.publisher.Mono;

import java.util.concurrent.TimeoutException;

/**
 * Implementa el puerto de salida de catalog consultando la API REST de ms-catalog.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class CatalogRestClientAdapter implements CatalogClientPort {

    private static final String SERVICE_NAME = "ms-catalog";

    private final WebClient catalogWebClient;

    @CircuitBreaker(name = SERVICE_NAME, fallbackMethod = "findProfileConditionsFallback")
    @RateLimiter(name = SERVICE_NAME, fallbackMethod = "findProfileConditionsFallback")
    @TimeLimiter(name = SERVICE_NAME, fallbackMethod = "findProfileConditionsFallback")
    @Override
    public Single<ProfileConditionsDto> findProfileConditions(ProfileCodeEnum profileCode, CustomerTypeEnum customerType) {
        Mono<ProfileConditionsDto> conditions = catalogWebClient.get()
                .uri(uriBuilder -> uriBuilder.path("/customer-profiles/lookup")
                        .queryParam("code", profileCode)
                        .queryParam("customerType", customerType)
                        .build())
                .retrieve()
                .onStatus(status -> status.isSameCodeAs(HttpStatus.NOT_FOUND), response -> {
                    log.warn("Profile conditions not configured in ms-catalog for {}/{}", profileCode, customerType);
                    return Mono.error(new CustomerProfileConditionsNotFoundException(profileCode));
                })
                .onStatus(HttpStatusCode::is5xxServerError, response -> {
                    log.error("ms-catalog answered with server error {}", response.statusCode().value());
                    return Mono.error(new CatalogServiceUnavailableException(
                            "received status " + response.statusCode().value()));
                })
                .bodyToMono(CatalogClientResponseDto.class)
                .map(response -> new ProfileConditionsDto(
                        response.isCreditCardRequired(),
                        response.minimumDailyAverageBalance(),
                        response.isMaintenanceFeeExempt()))
                .onErrorMap(WebClientRequestException.class, exception -> {
                    log.error("ms-catalog is not reachable", exception);
                    return new CatalogServiceUnavailableException(exception.getMessage());
                });

        return Single.fromPublisher(conditions);
    }

    private Single<ProfileConditionsDto> findProfileConditionsFallback(
            ProfileCodeEnum profileCode, CustomerTypeEnum customerType, Throwable throwable) {
        if (throwable instanceof CallNotPermittedException) {
            log.error("Circuit breaker OPEN para ms-catalog, perfil {}", profileCode);
            return Single.error(new CatalogServiceUnavailableException("circuit breaker open"));
        }
        if (throwable instanceof TimeoutException) {
            log.error("ms-catalog no respondió dentro del timeout configurado, perfil {}", profileCode);
            return Single.error(new CatalogServiceUnavailableException("timeout"));
        }

        log.warn("findProfileConditions fallback, perfil {}: {}", profileCode, throwable.getMessage());
        return Single.error(throwable);
    }
}
