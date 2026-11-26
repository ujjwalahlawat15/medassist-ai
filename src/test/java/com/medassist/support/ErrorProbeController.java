package com.medassist.support;

import java.math.BigDecimal;

import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import com.medassist.common.error.BusinessRuleViolationException;
import com.medassist.common.error.NotFoundException;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * TEST-ONLY controller (lives in src/test) that triggers each error path of the global exception
 * handling so the API error contract can be verified end to end. It is never packaged into the app.
 */
@RestController
@RequestMapping("/api/test-probe")
public class ErrorProbeController {

    public record ProbeRequest(@NotBlank String name, @NotNull @Positive Integer quantity,
            @NotNull @DecimalMin("0.00") BigDecimal amount) {
    }

    public record DecimalResponse(BigDecimal large, BigDecimal price) {
    }

    @PostMapping("/validation")
    ProbeRequest validation(@Valid @RequestBody ProbeRequest request) {
        return request;
    }

    @GetMapping("/params")
    String params(@RequestParam @Min(1) @Max(100) int size) {
        return "ok";
    }

    @GetMapping("/not-found")
    void notFound() {
        throw NotFoundException.of("Medicine", 42);
    }

    @GetMapping("/rule")
    void rule() {
        throw new BusinessRuleViolationException("BATCH_EXPIRED", "Batch PX2411 expired on 2026-10-31");
    }

    @GetMapping("/integrity")
    void integrity() {
        throw new DataIntegrityViolationException("duplicate key value violates unique constraint \"uk_secret\"");
    }

    @GetMapping("/unexpected")
    void unexpected() {
        throw new IllegalStateException("internal secret detail");
    }

    @GetMapping("/denied")
    void denied() {
        throw new AccessDeniedException("denied");
    }

    @GetMapping("/decimal")
    DecimalResponse decimal() {
        return new DecimalResponse(new BigDecimal("1E+3"), new BigDecimal("12.50"));
    }
}
