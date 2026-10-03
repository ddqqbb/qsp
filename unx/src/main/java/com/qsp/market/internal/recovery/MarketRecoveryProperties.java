package com.qsp.market.internal.recovery;

import com.qsp.market.application.MarketRecoverySettings;
import jakarta.annotation.PostConstruct;
import java.time.Duration;
import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "qsp.market.recovery")
public class MarketRecoveryProperties {
    private int pageSize = 20;
    private int maxPagesPerRun = 100;
    private Duration maxLookbackDuration = Duration.ofDays(7);
    private Duration overallRecoveryTimeout = Duration.ofMinutes(2);
    private Duration initialHistoryLookback = Duration.ofDays(1);
    private int maxAttemptsPerPage = 3;
    private Duration retryDelay = Duration.ofSeconds(1);
    private Duration maxRetryDelay = Duration.ofSeconds(30);
    private int reconciliationBars = 4;

    @PostConstruct
    public void validate() {
        settings();
        if (reconciliationBars < 2 || reconciliationBars > 20) {
            throw new IllegalArgumentException("reconciliationBars must be 2..20");
        }
    }

    public MarketRecoverySettings settings() {
        return new MarketRecoverySettings(pageSize, maxPagesPerRun, maxLookbackDuration,
                overallRecoveryTimeout, initialHistoryLookback, maxAttemptsPerPage,
                retryDelay, maxRetryDelay);
    }

    public int getPageSize() { return pageSize; }
    public void setPageSize(int pageSize) { this.pageSize = pageSize; }
    public int getMaxPagesPerRun() { return maxPagesPerRun; }
    public void setMaxPagesPerRun(int maxPagesPerRun) { this.maxPagesPerRun = maxPagesPerRun; }
    public Duration getMaxLookbackDuration() { return maxLookbackDuration; }
    public void setMaxLookbackDuration(Duration value) { this.maxLookbackDuration = value; }
    public Duration getOverallRecoveryTimeout() { return overallRecoveryTimeout; }
    public void setOverallRecoveryTimeout(Duration value) { this.overallRecoveryTimeout = value; }
    public Duration getInitialHistoryLookback() { return initialHistoryLookback; }
    public void setInitialHistoryLookback(Duration value) { this.initialHistoryLookback = value; }
    public int getMaxAttemptsPerPage() { return maxAttemptsPerPage; }
    public void setMaxAttemptsPerPage(int value) { this.maxAttemptsPerPage = value; }
    public Duration getRetryDelay() { return retryDelay; }
    public void setRetryDelay(Duration value) { this.retryDelay = value; }
    public Duration getMaxRetryDelay() { return maxRetryDelay; }
    public void setMaxRetryDelay(Duration value) { this.maxRetryDelay = value; }
    public int getReconciliationBars() { return reconciliationBars; }
    public void setReconciliationBars(int value) { this.reconciliationBars = value; }
}
