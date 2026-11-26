package com.medassist.common.config;

import java.math.BigDecimal;

import com.fasterxml.jackson.annotation.JsonFormat;
import tools.jackson.core.StreamWriteFeature;

import org.springframework.boot.jackson.autoconfigure.JsonMapperBuilderCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * JSON conventions for the API (Jackson 3, the Spring Boot 4 default).
 * <p>
 * Monetary amounts and rates are {@link BigDecimal}s and are written as JSON <em>strings</em>
 * in plain notation (e.g. {@code "1250.50"}, never {@code 1.2505E+3}). JavaScript numbers are
 * IEEE-754 doubles and would silently lose precision, so the frontend only formats these values
 * and never does arithmetic on them. String and numeric input are both accepted when reading.
 */
@Configuration(proxyBeanMethods = false)
class JacksonConfiguration {

    @Bean
    JsonMapperBuilderCustomizer decimalAsPlainStringCustomizer() {
        return builder -> builder
                .enable(StreamWriteFeature.WRITE_BIGDECIMAL_AS_PLAIN)
                .withConfigOverride(BigDecimal.class,
                        override -> override.setFormat(JsonFormat.Value.forShape(JsonFormat.Shape.STRING)));
    }
}
