/**
 * Shared kernel used by every business module: error handling, API response types,
 * web infrastructure (correlation ids), and cross-cutting configuration.
 * <p>
 * Declared {@code OPEN} so other modules may use its sub-packages directly. Business logic
 * must never be placed here.
 */
@ApplicationModule(displayName = "Common (shared kernel)", type = ApplicationModule.Type.OPEN)
package com.medassist.common;

import org.springframework.modulith.ApplicationModule;
