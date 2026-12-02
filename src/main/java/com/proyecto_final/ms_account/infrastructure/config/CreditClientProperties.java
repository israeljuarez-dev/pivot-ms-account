package com.proyecto_final.ms_account.infrastructure.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "clients.credit")
public record CreditClientProperties(String baseUrl) {
}
