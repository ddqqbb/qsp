package architecturefixture.strategy.domain.runtime;

import com.qsp.common.time.QspClock;
import com.qsp.market.internal.persistence.JooqMarketKlineRepository;
import com.qsp.strategy.internal.version.JooqStrategyVersionRepository;
import java.net.http.HttpClient;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Random;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;
import org.jooq.DSLContext;
import org.springframework.context.ApplicationContext;

// Compile-only violations: each dependency must be rejected by the production runtime rules.
class JooqRepositoryUse { DSLContext jooq; JooqStrategyVersionRepository repository; }
class NetworkUse { HttpClient client; }
class QspClockUse { QspClock clock; Instant read() { return clock.now(); } }
class PrivateModuleUse { JooqMarketKlineRepository marketRepository; }
class SpringStateUse { ApplicationContext context; }
class WallClockUse {
    Instant instant() { return Instant.now(); }
    LocalDateTime local() { return LocalDateTime.now(); }
    long millis() { return System.currentTimeMillis(); }
    Clock utc() { return Clock.systemUTC(); }
    Clock localClock() { return Clock.systemDefaultZone(); }
    Clock zoned() { return Clock.system(ZoneId.of("UTC")); }
}
class RandomUse {
    UUID id() { return UUID.randomUUID(); }
    double value() { return Math.random(); }
    Random generator() { return new Random(); }
    ThreadLocalRandom threadLocal() { return ThreadLocalRandom.current(); }
}
