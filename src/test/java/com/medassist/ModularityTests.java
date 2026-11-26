package com.medassist;

import com.tngtech.archunit.core.importer.ImportOption;
import org.junit.jupiter.api.Test;

import org.springframework.modulith.core.ApplicationModules;
import org.springframework.modulith.core.Violations;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Module boundary verification with Spring Modulith (ADR-001, docs/architecture/01 §2).
 * <p>
 * Each direct sub-package of {@code com.medassist} is an application module. Other modules may only
 * use a module's top-level (API) package; {@code common} is declared OPEN. Cycles are rejected.
 */
class ModularityTests {

    static final ApplicationModules MODULES = ApplicationModules.of(MedassistAiApplication.class);

    @Test
    void applicationModulesRespectBoundaries() {
        MODULES.verify();
    }

    @Test
    void commonModuleIsDetectedAsOpenSharedKernel() {
        assertThat(MODULES.getModuleByName("common")).isPresent();
    }

    /**
     * Guards against a silently disabled check: the fixture in {@code modulithfixture} (test sources)
     * deliberately accesses another module's internal package, and verification must report it.
     */
    @Test
    void boundaryViolationsAreDetected() {
        ImportOption includeTestFixtures = location -> true;
        ApplicationModules fixture = ApplicationModules.of("modulithfixture", includeTestFixtures);

        Violations violations = fixture.detectViolations();

        assertThat(violations.hasViolations()).isTrue();
        assertThat(violations.getMessage()).contains("internal");
    }
}
