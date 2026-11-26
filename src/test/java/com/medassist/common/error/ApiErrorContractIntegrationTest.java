package com.medassist.common.error;

import com.medassist.support.IntegrationTest;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.notNullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Verifies the standard error contract (docs/architecture/04-api-contracts.md §1): every error is
 * {@code application/problem+json} with {@code status}, {@code code} and {@code traceId}, validation
 * errors list the offending fields, and internal details never leak.
 */
@IntegrationTest
@WithMockUser
class ApiErrorContractIntegrationTest {

    private static final String PROBE = "/api/test-probe";

    @Autowired
    MockMvc mockMvc;

    @Test
    void bodyValidationFailureListsEveryInvalidField() throws Exception {
        mockMvc.perform(post(PROBE + "/validation").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\" \",\"quantity\":0,\"amount\":\"-1.00\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.code").value("VALIDATION_FAILED"))
                .andExpect(jsonPath("$.traceId", notNullValue()))
                .andExpect(jsonPath("$.errors", hasSize(3)))
                .andExpect(jsonPath("$.errors[?(@.field == 'name')]").exists())
                .andExpect(jsonPath("$.errors[?(@.field == 'quantity')]").exists())
                .andExpect(jsonPath("$.errors[?(@.field == 'amount')]").exists());
    }

    @Test
    void validBodyIsAcceptedAndDecimalsRoundTripAsStrings() throws Exception {
        mockMvc.perform(post(PROBE + "/validation").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Paracip 500\",\"quantity\":2,\"amount\":\"12.50\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.amount").value("12.50"));
    }

    @Test
    void requestParameterValidationFailure() throws Exception {
        mockMvc.perform(get(PROBE + "/params").param("size", "500"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_FAILED"))
                .andExpect(jsonPath("$.errors[0].field").value("size"));
    }

    @Test
    void malformedJsonIsReportedWithoutParserDetails() throws Exception {
        mockMvc.perform(post(PROBE + "/validation").contentType(MediaType.APPLICATION_JSON).content("{not json"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("MALFORMED_REQUEST"))
                .andExpect(jsonPath("$.detail", not(containsString("Unexpected character"))));
    }

    @Test
    void notFoundException() throws Exception {
        mockMvc.perform(get(PROBE + "/not-found"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("NOT_FOUND"))
                .andExpect(jsonPath("$.detail").value("Medicine 42 was not found"));
    }

    @Test
    void businessRuleViolationUsesItsOwnCodeAnd422() throws Exception {
        mockMvc.perform(get(PROBE + "/rule"))
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.code").value("BATCH_EXPIRED"))
                .andExpect(jsonPath("$.detail").value("Batch PX2411 expired on 2026-10-31"));
    }

    @Test
    void dataIntegrityViolationDoesNotLeakSql() throws Exception {
        mockMvc.perform(get(PROBE + "/integrity"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("DATA_INTEGRITY_VIOLATION"))
                .andExpect(content().string(not(containsString("uk_secret"))));
    }

    @Test
    void unexpectedExceptionReturnsGeneric500() throws Exception {
        mockMvc.perform(get(PROBE + "/unexpected"))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.code").value("INTERNAL_ERROR"))
                .andExpect(content().string(not(containsString("internal secret detail"))));
    }

    @Test
    void accessDeniedFromControllerBecomes403ProblemNot500() throws Exception {
        mockMvc.perform(get(PROBE + "/denied"))
                .andExpect(status().isForbidden())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.code").value("ACCESS_DENIED"));
    }

    @Test
    void unsupportedMethodGetsFrameworkProblemEnrichedWithCode() throws Exception {
        mockMvc.perform(delete(PROBE + "/decimal"))
                .andExpect(status().isMethodNotAllowed())
                .andExpect(jsonPath("$.code").value("METHOD_NOT_ALLOWED"))
                .andExpect(jsonPath("$.traceId", notNullValue()));
    }

    @Test
    void unknownPathForAuthenticatedUserIsProblem404WithCode() throws Exception {
        mockMvc.perform(get(PROBE + "/does-not-exist"))
                .andExpect(status().isNotFound())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.code").value("NOT_FOUND"))
                .andExpect(jsonPath("$.traceId", notNullValue()));
    }

    @Test
    void bigDecimalIsSerialisedAsPlainString() throws Exception {
        mockMvc.perform(get(PROBE + "/decimal"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.large").value("1000"))
                .andExpect(jsonPath("$.price").value("12.50"));
    }

    @Test
    void traceIdInBodyMatchesCorrelationHeader() throws Exception {
        mockMvc.perform(get(PROBE + "/not-found").header("X-Correlation-Id", "probe-trace-0001"))
                .andExpect(header().string("X-Correlation-Id", "probe-trace-0001"))
                .andExpect(jsonPath("$.traceId").value("probe-trace-0001"));
    }
}
