package com.qsp.infrastructure.web;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

/** Creates per-request transport identity and removes it before servlet thread reuse. */
@Component("qspRequestContextFilter")
public final class RequestContextFilter extends OncePerRequestFilter {

    private static final Logger LOGGER = LoggerFactory.getLogger(RequestContextFilter.class);

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        // A client-supplied request ID is never authoritative for this HTTP attempt.
        String requestId = UUID.randomUUID().toString();
        String incomingCorrelation = request.getHeader(RequestContext.CORRELATION_HEADER);
        String correlationId = validUuid(incomingCorrelation) ? incomingCorrelation : UUID.randomUUID().toString();
        if (correlationId.equals(requestId)) {
            correlationId = UUID.randomUUID().toString();
        }
        RequestContext context = new RequestContext(requestId, correlationId);
        request.setAttribute(RequestContext.ATTRIBUTE, context);
        response.setHeader(RequestContext.REQUEST_HEADER, requestId);
        response.setHeader(RequestContext.CORRELATION_HEADER, correlationId);
        MDC.put("requestId", requestId);
        MDC.put("correlationId", correlationId);
        try {
            chain.doFilter(request, response);
        } finally {
            try {
                LOGGER.info("HTTP request completed requestId={} correlationId={} status={}",
                        requestId, correlationId, response.getStatus());
            } finally {
                MDC.remove("requestId");
                MDC.remove("correlationId");
                request.removeAttribute(RequestContext.ATTRIBUTE);
            }
        }
    }

    private static boolean validUuid(String value) {
        if (value == null || value.length() != 36) {
            return false;
        }
        try {
            return UUID.fromString(value).toString().equals(value);
        } catch (IllegalArgumentException ignored) {
            return false;
        }
    }
}
