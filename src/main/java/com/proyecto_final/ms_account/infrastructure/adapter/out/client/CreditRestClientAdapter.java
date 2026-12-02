package com.proyecto_final.ms_account.infrastructure.adapter.out.client;

import com.proyecto_final.ms_account.application.port.out.client.CreditClientPort;
import com.proyecto_final.ms_account.domain.exception.CreditServiceUnavailableException;
import io.github.resilience4j.circuitbreaker.CallNotPermittedException;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.ratelimiter.annotation.RateLimiter;
import io.github.resilience4j.timelimiter.annotation.TimeLimiter;
import io.reactivex.rxjava3.core.Single;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientRequestException;
import reactor.core.publisher.Mono;

import java.util.concurrent.TimeoutException;

/**
 * Implementa el puerto de salida de credit consultando la API REST de ms-credit.
 * "Tarjeta de crédito" se identifica con el tipo CREDIT_CARD en ms-credit.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class CreditRestClientAdapter implements CreditClientPort {

    private static final String SERVICE_NAME = "ms-credit";
    private static final String CREDIT_CARD_TYPE = "CREDIT_CARD";

    private final WebClient creditWebClient;

    @CircuitBreaker(name = SERVICE_NAME, fallbackMethod = "hasActiveCreditCardFallback")
    @RateLimiter(name = SERVICE_NAME, fallbackMethod = "hasActiveCreditCardFallback")
    @TimeLimiter(name = SERVICE_NAME, fallbackMethod = "hasActiveCreditCardFallback")
    @Override
    public Single<Boolean> hasActiveCreditCard(String customerId) {
        Mono<Boolean> hasCreditCard = creditWebClient.get()
                .uri(uriBuilder -> uriBuilder.path("/credits/customers/{customerId}/count")
                        .queryParam("type", CREDIT_CARD_TYPE)
                        .build(customerId))
                .retrieve()
                .onStatus(HttpStatusCode::is5xxServerError, response -> {
                    log.error("ms-credit answered with server error {}", response.statusCode().value());
                    return Mono.error(new CreditServiceUnavailableException(
                            "received status " + response.statusCode().value()));
                })
                .bodyToMono(Long.class)
                .map(count -> count > 0)
                .onErrorMap(WebClientRequestException.class, exception -> {
                    log.error("ms-credit is not reachable", exception);
                    return new CreditServiceUnavailableException(exception.getMessage());
                });

        return Single.fromPublisher(hasCreditCard);
    }

    private Single<Boolean> hasActiveCreditCardFallback(String customerId, Throwable throwable) {
        if (throwable instanceof CallNotPermittedException) {
            log.error("Circuit breaker OPEN para ms-credit, cliente {}", customerId);
            return Single.error(new CreditServiceUnavailableException("circuit breaker open"));
        }
        if (throwable instanceof TimeoutException) {
            log.error("ms-credit no respondió dentro del timeout configurado, cliente {}", customerId);
            return Single.error(new CreditServiceUnavailableException("timeout"));
        }

        log.warn("hasActiveCreditCard fallback, cliente {}: {}", customerId, throwable.getMessage());
        return Single.error(throwable);
    }
}
