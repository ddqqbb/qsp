package com.qsp.testsupport;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.UUID;
import org.junit.jupiter.api.RepeatedTest;
import org.springframework.jdbc.core.JdbcTemplate;

class PostgreSqlIntegrationTestSupportIT extends PostgreSqlIntegrationTestSupport {
    private static final UUID STRATEGY = UUID.fromString("00000000-0000-0000-0000-0000000000a1");
    private static final UUID VERSION = UUID.fromString("00000000-0000-0000-0000-0000000000a2");
    private static final UUID PUBLICATION = UUID.fromString("00000000-0000-0000-0000-0000000000a3");
    private static final Instant AT = Instant.parse("2026-10-02T00:00:00Z");
    private static final OffsetDateTime SQL_AT = OffsetDateTime.ofInstant(AT, ZoneOffset.UTC);

    @RepeatedTest(2)
    void eachTestStartsCleanButMigrationHistorySurvivesAndFkGraphCanBeTruncated() {
        var jdbc = new JdbcTemplate(postgresDataSource());
        assertEquals(16, postgresMigrationsExecuted());
        assertEquals(16, jdbc.queryForObject("SELECT count(*) FROM flyway_schema_history", Integer.class));
        for (var table : new String[] {"strategy", "strategy_version", "event_publication"}) {
            assertEquals(0, jdbc.queryForObject("SELECT count(*) FROM " + table, Integer.class));
        }
        jdbc.update("INSERT INTO strategy (id, name, description, status, created_at, updated_at) "
                + "VALUES (?, 'test', '', 'ACTIVE', ?, ?)", STRATEGY, SQL_AT, SQL_AT);
        jdbc.update("INSERT INTO strategy_version (id, strategy_id, version_number, status, definition_json, "
                + "draft_snapshot_id, creator_type, creator_id, created_at) "
                + "VALUES (?, ?, 1, 'DRAFT', '{}'::jsonb, ?, 'HUMAN', 'test', ?)", VERSION, STRATEGY,
                UUID.fromString("00000000-0000-0000-0000-0000000000a4"), SQL_AT);
        jdbc.update("INSERT INTO event_publication (id, listener_id, event_type, serialized_event, "
                + "publication_date) VALUES (?, 'test', 'test', '{}', ?)", PUBLICATION, SQL_AT);
        assertEquals(1, jdbc.queryForObject("SELECT count(*) FROM strategy_version", Integer.class));
        assertEquals(1, jdbc.queryForObject("SELECT count(*) FROM event_publication", Integer.class));
        assertTrue(jdbc.queryForObject("SELECT success FROM flyway_schema_history WHERE version='001'",
                Boolean.class));
    }
}
