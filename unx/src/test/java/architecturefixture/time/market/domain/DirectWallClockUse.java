package architecturefixture.time.market.domain;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZonedDateTime;

public class DirectWallClockUse {

    public void readSystemTime() {
        Instant.now();
        System.currentTimeMillis();
        LocalDateTime.now();
        ZonedDateTime.now();
    }
}
