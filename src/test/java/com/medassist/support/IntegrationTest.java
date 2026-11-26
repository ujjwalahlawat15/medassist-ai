package com.medassist.support;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.TestPropertySource;

/**
 * Full application context + MockMvc + Testcontainers PostgreSQL.
 * <p>
 * Every integration test uses exactly this configuration so Spring's test-context cache shares one
 * application context and one database container across the suite (important on low-memory machines).
 * API docs are enabled here because they are off in the base configuration.
 */
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@Documented
@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
@TestPropertySource(properties = {
        "springdoc.api-docs.enabled=true",
        "medassist.cors.allowed-origins=http://localhost:5173"
})
public @interface IntegrationTest {
}
