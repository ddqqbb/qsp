package com.qsp.market.application;

import com.qsp.market.domain.KlineProcessingPolicy;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import java.util.Objects;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.transaction.annotation.Transactional;

/** Single Market application ingestion boundary; transition decisions belong to the repository. */
public class ProcessMarketKlineUseCase {
    private static final Logger LOG = LoggerFactory.getLogger(ProcessMarketKlineUseCase.class);
    private final MarketKlineRepository repository;
    private final MeterRegistry meters;

    public ProcessMarketKlineUseCase(MarketKlineRepository repository, MeterRegistry meters) {
        this.repository = Objects.requireNonNull(repository);
        this.meters = Objects.requireNonNull(meters);
    }

    @Transactional
    public KlineProcessingResult process(MarketKlineEnvelope envelope, KlineProcessingPolicy policy) {
        if (envelope == null || policy == null) {
            meters.counter("qsp.market.kline.rejected", "reason", "INVALID_KLINE").increment();
            throw new KlineProcessingException(KlineProcessingReasonCode.INVALID_KLINE,
                    "Market Kline envelope and processing policy are required", null);
        }
        Timer.Sample sample = Timer.start(meters);
        KlineWriteResult write;
        try {
            write = repository.write(new MarketKlineWrite(envelope.kline(), envelope.source(), envelope.receivedAt()));
        } catch (RuntimeException failure) {
            meters.counter("qsp.market.kline.rejected", "reason", "PERSISTENCE_FAILED").increment();
            sample.stop(Timer.builder("qsp.market.kline.processing_duration")
                    .tag("policy", policy.name()).register(meters));
            LOG.error("Market Kline persistence failed symbol={} interval={} openTime={} policy={} source={} channel={} correlationId={} reason=PERSISTENCE_FAILED",
                    envelope.kline().symbol(), envelope.kline().interval(), envelope.kline().openTime(),
                    policy, envelope.source(), envelope.channel(), envelope.correlationId());
            throw new KlineProcessingException(KlineProcessingReasonCode.PERSISTENCE_FAILED,
                    "Market Kline processing persistence failed", failure);
        }
        KlineProcessingAction action;
        KlineProcessingReasonCode reason;
        switch (write.outcome()) {
            case INSERTED_OPEN -> { action = KlineProcessingAction.INSERTED; reason = KlineProcessingReasonCode.NEW_OPEN_KLINE; }
            case UPDATED_OPEN -> { action = KlineProcessingAction.UPDATED; reason = KlineProcessingReasonCode.OPEN_KLINE_UPDATED; }
            case INSERTED_CLOSED -> { action = KlineProcessingAction.CLOSED; reason = KlineProcessingReasonCode.NEW_CLOSED_KLINE; }
            case CLOSED_OPEN -> { action = KlineProcessingAction.CLOSED; reason = KlineProcessingReasonCode.OPEN_TO_CLOSED; }
            case DUPLICATE_OPEN -> { action = KlineProcessingAction.IGNORED; reason = KlineProcessingReasonCode.DUPLICATE_OPEN; }
            case DUPLICATE_CLOSED -> { action = KlineProcessingAction.IGNORED; reason = KlineProcessingReasonCode.DUPLICATE_CLOSED; }
            case STALE_OPEN -> { action = KlineProcessingAction.IGNORED; reason = KlineProcessingReasonCode.OUTDATED_OPEN_UPDATE; }
            case OPEN_AFTER_CLOSED -> { action = KlineProcessingAction.IGNORED; reason = KlineProcessingReasonCode.STALE_OPEN_AFTER_CLOSED; }
            case CLOSED_CONFLICT -> { action = KlineProcessingAction.REJECTED; reason = KlineProcessingReasonCode.CLOSED_DATA_CONFLICT; }
            default -> throw new IllegalStateException("Unmapped repository Kline outcome");
        }
        var result = new KlineProcessingResult(write.key(), action, write.previousState(), write.currentState(),
                true, write.changed(), write.firstCloseTransition(), false, reason,
                policy, envelope.source(), envelope.channel(), envelope.receivedAt(), envelope.correlationId());
        meters.counter("qsp.market.kline.processed", "policy", policy.name(), "action", action.name()).increment();
        switch (write.outcome()) {
            case UPDATED_OPEN -> meters.counter("qsp.market.kline.open_updates").increment();
            case INSERTED_CLOSED, CLOSED_OPEN -> meters.counter("qsp.market.kline.closed").increment();
            case DUPLICATE_OPEN, DUPLICATE_CLOSED -> meters.counter("qsp.market.kline.duplicates").increment();
            case CLOSED_CONFLICT -> {
                meters.counter("qsp.market.kline.conflicts").increment();
                meters.counter("qsp.market.kline.rejected", "reason", reason.name()).increment();
            }
            default -> { }
        }
        if (action == KlineProcessingAction.REJECTED) {
            LOG.warn("Market Kline outcome symbol={} interval={} openTime={} state={} source={} channel={} policy={} action={} reason={} correlationId={}",
                    write.key().symbol(), write.key().interval(), write.key().openTime(), envelope.kline().state(),
                    envelope.source(), envelope.channel(), policy, action, reason, envelope.correlationId());
        }
        sample.stop(Timer.builder("qsp.market.kline.processing_duration")
                .tag("policy", policy.name()).register(meters));
        return result;
    }
}
