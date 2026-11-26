package com.medassist.common.config;

import java.util.List;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Browser origins allowed to call the API ({@code medassist.cors.allowed-origins}, comma-separated
 * via {@code APP_CORS_ORIGINS}). Empty means no cross-origin access; wildcards are rejected
 * because the API will use credentialed requests (refresh-token cookie) from Phase 2.
 */
@ConfigurationProperties("medassist.cors")
public record CorsProperties(List<String> allowedOrigins) {

    public CorsProperties {
        allowedOrigins = allowedOrigins == null ? List.of()
                : allowedOrigins.stream().map(String::trim).filter(origin -> !origin.isEmpty()).toList();
        if (allowedOrigins.stream().anyMatch(origin -> origin.contains("*"))) {
            throw new IllegalArgumentException(
                    "medassist.cors.allowed-origins must list explicit origins; wildcards are not allowed");
        }
    }
}
