package com.medassist.common.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;

import org.springframework.beans.factory.ObjectProvider;
import org.springframework.boot.info.BuildProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * OpenAPI document metadata. The document is served at {@code /v3/api-docs} (Swagger UI at
 * {@code /swagger-ui.html}) only when springdoc is enabled, which is the {@code dev} profile by default.
 * Only {@code /api/**} endpoints are included (see {@code springdoc.paths-to-match}).
 */
@Configuration(proxyBeanMethods = false)
class OpenApiConfiguration {

    @Bean
    OpenAPI medassistOpenApi(ObjectProvider<BuildProperties> buildProperties) {
        BuildProperties build = buildProperties.getIfAvailable();
        String version = build != null ? build.getVersion() : "dev";
        return new OpenAPI().info(new Info()
                .title("MedAssist AI API")
                .version(version)
                .description("""
                        Pharmacy management platform API.
                        Errors use RFC 9457 problem details (application/problem+json) with additional \
                        `code` and `traceId` fields. Monetary values are decimal strings."""));
    }
}
