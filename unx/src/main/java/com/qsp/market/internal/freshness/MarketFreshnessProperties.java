package com.qsp.market.internal.freshness;

import jakarta.annotation.PostConstruct;
import java.time.Duration;
import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "qsp.market.freshness")
public class MarketFreshnessProperties {
    private Duration allowedCloseDelay;

    @PostConstruct
    public void validate() {
        if (allowedCloseDelay == null || allowedCloseDelay.isNegative()) {
            throw new IllegalArgumentException("allowedCloseDelay must be configured and non-negative");
        }
    }

    public Duration getAllowedCloseDelay() { return allowedCloseDelay; }
    public void setAllowedCloseDelay(Duration allowedCloseDelay) { this.allowedCloseDelay = allowedCloseDelay; }
}
