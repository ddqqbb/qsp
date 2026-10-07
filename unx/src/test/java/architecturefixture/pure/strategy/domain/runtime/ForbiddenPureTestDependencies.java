package architecturefixture.pure.strategy.domain.runtime;

import java.net.http.HttpClient;
import java.time.Duration;
import java.util.concurrent.TimeUnit;
import org.springframework.context.ApplicationContext;
import org.testcontainers.containers.PostgreSQLContainer;

// Compile-only fixtures for the pure unit-test boundary; no test method executes them.
class SpringSetupTest { ApplicationContext context; }
class PostgresSetupTest { PostgreSQLContainer<?> container; }
class NetworkSetupTest { HttpClient client; }
class ThreadSleepTest {
    void single() throws InterruptedException { Thread.sleep(1L); }
    void nanos() throws InterruptedException { Thread.sleep(1L, 1); }
    void duration() throws InterruptedException { Thread.sleep(Duration.ofMillis(1)); }
}
class TimeUnitSleepTest {
    void sleep() throws InterruptedException { TimeUnit.SECONDS.sleep(1L); }
}
