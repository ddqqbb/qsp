package com.qsp;

import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.read.ListAppender;
import com.qsp.infrastructure.web.ApiException;
import com.qsp.infrastructure.web.CursorToken;
import com.qsp.infrastructure.web.RequestContextFilter;
import com.qsp.infrastructure.web.Revision;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.Map;
import java.util.Set;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.slf4j.MDC;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.context.WebApplicationContext;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@ActiveProfiles("test")
class ApiFoundationMvcTest {

    private static final String CORRELATION = "123e4567-e89b-12d3-a456-426614174000";
    @Autowired private WebApplicationContext context;
    @Autowired private RequestContextFilter filter;
    @Autowired private tools.jackson.databind.json.JsonMapper mapper;
    private MockMvc mvc;

    @BeforeEach
    void setup() {
        mvc = MockMvcBuilders.webAppContextSetup(context).addFilters(filter).build();
    }

    @Test
    void idsAndMdcAreScopedToEachRequestEvenOnSameThread() throws Exception {
        var first = mvc.perform(get("/api/v1/_test/context")
                        .header("X-Request-Id", "client-supplied")
                        .header("X-Correlation-Id", CORRELATION))
                .andExpect(status().isOk())
                .andExpect(header().string("X-Correlation-Id", CORRELATION))
                .andExpect(jsonPath("$.correlationId").value(CORRELATION))
                .andReturn();
        String firstId = first.getResponse().getHeader("X-Request-Id");
        assertTrue(firstId.matches("[0-9a-f-]{36}"));
        assertNotEquals("client-supplied", firstId);
        assertEquals(firstId, mapper
                .readTree(first.getResponse().getContentAsString()).get("requestId").asText());
        assertNull(MDC.get("requestId"));
        assertNull(MDC.get("correlationId"));

        mvc.perform(get("/api/v1/_test/context")
                        .header("X-Request-Id", "x".repeat(200))
                        .header("X-Correlation-Id", "malformed"))
                .andExpect(status().isOk())
                .andExpect(header().exists("X-Request-Id"))
                .andExpect(header().exists("X-Correlation-Id"));

        var second = mvc.perform(get("/api/v1/_test/context")
                        .header("X-Correlation-Id", "oversized-" + "x".repeat(200)))
                .andExpect(status().isOk())
                .andExpect(header().exists("X-Request-Id"))
                .andExpect(header().exists("X-Correlation-Id"))
                .andReturn();
        String secondId = second.getResponse().getHeader("X-Request-Id");
        String secondCorrelation = second.getResponse().getHeader("X-Correlation-Id");
        assertNotEquals(firstId, secondId);
        assertNotEquals(CORRELATION, secondCorrelation);
        assertNotEquals(secondId, secondCorrelation);
        assertTrue(secondCorrelation.matches("[0-9a-f-]{36}"));
        assertNull(MDC.get("requestId"));
        assertNull(MDC.get("correlationId"));
    }

    @Test
    void validationErrorsNeverEchoRejectedSecret() throws Exception {
        String body = mvc.perform(post("/api/v1/_test/validate")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"token\":\"super-secret-sentinel\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errorCode").value("VALIDATION_FAILED"))
                .andExpect(jsonPath("$.fieldErrors[0].field").value("token"))
                .andExpect(jsonPath("$.fieldErrors[0].rejectedValueSummary").isEmpty())
                .andExpect(jsonPath("$.requestId").isNotEmpty())
                .andExpect(jsonPath("$.correlationId").isNotEmpty())
                .andReturn().getResponse().getContentAsString();
        assertTrue(!body.contains("super-secret-sentinel"));
    }

    @Test
    void notFoundConflictAndInternalUseCanonicalSafeEnvelope() throws Exception {
        mvc.perform(get("/api/v1/_test/not-found"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.errorCode").value("RESOURCE_NOT_FOUND"));
        mvc.perform(get("/api/v1/unknown-route"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.errorCode").value("RESOURCE_NOT_FOUND"));
        mvc.perform(get("/api/v1/_test/conflict"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.errorCode").value("CONFLICT"));
        var internal = mvc.perform(get("/api/v1/_test/internal"))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.errorCode").value("INTERNAL_ERROR"))
                .andExpect(jsonPath("$.timestamp").isNotEmpty())
                .andExpect(jsonPath("$.details").isArray())
                .andReturn();
        String json = internal.getResponse().getContentAsString();
        assertTrue(!json.contains("SELECT secret"));
        assertTrue(!json.contains("super-secret"));
        assertTrue(!json.contains("IllegalStateException"));
        assertTrue(!json.contains("ApiFoundationMvcTest"));
        assertEquals(internal.getResponse().getHeader("X-Request-Id"),
                mapper.readTree(json).get("requestId").asText());
    }

    @Test
    void requestAndInternalErrorLogsContainSafeCorrelationMetadata() throws Exception {
        Logger requestLogger = (Logger) LoggerFactory.getLogger(RequestContextFilter.class);
        Logger errorLogger = (Logger) LoggerFactory.getLogger(com.qsp.infrastructure.web.ApiExceptionHandler.class);
        ListAppender<ILoggingEvent> requestEvents = new ListAppender<>();
        ListAppender<ILoggingEvent> errorEvents = new ListAppender<>();
        requestEvents.start();
        errorEvents.start();
        requestLogger.addAppender(requestEvents);
        errorLogger.addAppender(errorEvents);
        try {
            var response = mvc.perform(get("/api/v1/_test/internal")
                            .header("X-Correlation-Id", CORRELATION)
                            .header("Authorization", "Bearer fake-secret")
                            .header("Cookie", "session=fake-secret")
                            .header("Idempotency-Key", "fake-key"))
                    .andExpect(status().isInternalServerError())
                    .andExpect(jsonPath("$.errorCode").value("INTERNAL_ERROR"))
                    .andReturn().getResponse();
            String requestId = response.getHeader("X-Request-Id");
            String responseBody = response.getContentAsString();
            assertTrue(requestId.matches("[0-9a-f-]{36}"));
            assertEquals(CORRELATION, response.getHeader("X-Correlation-Id"));
            assertTrue(!responseBody.contains("fake-secret"));
            assertTrue(!responseBody.contains("SELECT secret"));
            assertTrue(!responseBody.contains("IllegalStateException"));

            assertEquals(1, requestEvents.list.size());
            assertEquals(1, errorEvents.list.size());
            ILoggingEvent requestEvent = requestEvents.list.getFirst();
            ILoggingEvent errorEvent = errorEvents.list.getFirst();
            assertTrue(requestEvent.getFormattedMessage().contains("requestId=" + requestId));
            assertTrue(requestEvent.getFormattedMessage().contains("correlationId=" + CORRELATION));
            assertTrue(errorEvent.getFormattedMessage().contains("requestId=" + requestId));
            assertTrue(errorEvent.getFormattedMessage().contains("correlationId=" + CORRELATION));
            assertTrue(errorEvent.getFormattedMessage().contains("exceptionClass=java.lang.IllegalStateException"));
            assertTrue(errorEvent.getFormattedMessage().contains("message=Internal server error"));
            assertEquals(Set.of("requestId", "correlationId"), errorEvent.getMDCPropertyMap().keySet());
            assertEquals(requestId, errorEvent.getMDCPropertyMap().get("requestId"));
            assertEquals(CORRELATION, errorEvent.getMDCPropertyMap().get("correlationId"));
            for (ILoggingEvent event : new ILoggingEvent[] {requestEvent, errorEvent}) {
                String logged = event.getFormattedMessage();
                assertTrue(!logged.contains("fake-secret"));
                assertTrue(!logged.contains("fake-key"));
                assertTrue(!logged.contains("SELECT secret"));
                assertTrue(!logged.contains("credentials"));
                assertNull(event.getThrowableProxy());
            }
            assertNull(MDC.get("requestId"));
            assertNull(MDC.get("correlationId"));
        } finally {
            requestLogger.detachAppender(requestEvents);
            errorLogger.detachAppender(errorEvents);
            requestEvents.stop();
            errorEvents.stop();
        }
    }

    @Test
    void invalidCursorAndNegativeRevisionAreClientErrors() throws Exception {
        mvc.perform(get("/api/v1/_test/cursor").param("cursor", "v1.bad.bad"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errorCode").value("INVALID_CURSOR"));
        String cursor = CursorToken.encode("sort-key|tie-breaker").value();
        mvc.perform(get("/api/v1/_test/cursor").param("cursor", cursor))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.payload").value("sort-key|tie-breaker"));
        mvc.perform(get("/api/v1/_test/revision").param("value", "-1"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errorCode").value("VALIDATION_FAILED"));
        mvc.perform(get("/api/v1/_test/revision").param("value", "9223372036854775807"))
                .andExpect(status().isOk());
    }

    @Test
    void existingInstantAndDecimalStringPoliciesApplyToMvcResponse() throws Exception {
        mvc.perform(get("/api/v1/_test/serialization"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.instant").value("2026-09-30T12:34:56.789Z"))
                .andExpect(jsonPath("$.amount").value("9007199254740993.000000000000000001"));
    }

    @TestConfiguration
    static class FixtureConfiguration {
        @Bean
        FixtureController fixtureController() {
            return new FixtureController();
        }
    }

    record Input(@NotBlank @Size(max = 3) String token) {
    }

    @RestController
    static class FixtureController {
        @GetMapping("/api/v1/_test/context")
        Map<String, String> context() {
            return Map.of("requestId", MDC.get("requestId"), "correlationId", MDC.get("correlationId"));
        }

        @PostMapping("/api/v1/_test/validate")
        void validate(@Valid @RequestBody Input input) {
        }

        @GetMapping("/api/v1/_test/not-found")
        void notFound() {
            throw ApiException.notFound();
        }

        @GetMapping("/api/v1/_test/conflict")
        void conflict() {
            throw ApiException.conflict();
        }

        @GetMapping("/api/v1/_test/internal")
        void internal() {
            throw new IllegalStateException("SELECT secret FROM credentials; super-secret");
        }

        @GetMapping("/api/v1/_test/cursor")
        Map<String, String> cursor(@RequestParam String cursor) {
            return Map.of("payload", CursorToken.decode(cursor));
        }

        @GetMapping("/api/v1/_test/revision")
        Map<String, Long> revision(@RequestParam long value) {
            return Map.of("revision", new Revision(value).value());
        }

        @GetMapping("/api/v1/_test/serialization")
        Map<String, Object> serialization() {
            return Map.of("instant", Instant.parse("2026-09-30T12:34:56.789Z"),
                    "amount", new BigDecimal("9007199254740993.000000000000000001"));
        }
    }
}
