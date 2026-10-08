package com.qsp.infrastructure;

import static com.qsp.infrastructure.jooq.generated.tables.FlywaySchemaHistory.FLYWAY_SCHEMA_HISTORY;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.DriverManager;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import org.flywaydb.core.Flyway;
import org.jooq.SQLDialect;
import org.jooq.impl.DSL;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.jdbc.datasource.SingleConnectionDataSource;
import org.springframework.transaction.support.TransactionTemplate;
import org.testcontainers.containers.PostgreSQLContainer;

class PostgresInfrastructureIT {

    @Test
    void migratedPostgresSupportsJooqTransactionsAndExactValues() throws Exception {
        try (var postgres = new PostgreSQLContainer<>("postgres:18.6")) {
            postgres.start();

            var flyway = Flyway.configure()
                    .dataSource(postgres.getJdbcUrl(), postgres.getUsername(), postgres.getPassword())
                    .locations("classpath:db/migration")
                    .load();
            assertEquals(12, flyway.migrate().migrationsExecuted);
            assertTrue(flyway.validateWithResult().validationSuccessful);

            try (var connection = DriverManager.getConnection(
                            postgres.getJdbcUrl(), postgres.getUsername(), postgres.getPassword())) {
                assertEquals(Connection.TRANSACTION_READ_COMMITTED, connection.getTransactionIsolation());
                var dsl = DSL.using(connection, SQLDialect.POSTGRES);
                assertTrue(dsl.fetchValue("SHOW server_version").toString().startsWith("18."));
                var history = dsl.selectFrom(FLYWAY_SCHEMA_HISTORY)
                        .where(FLYWAY_SCHEMA_HISTORY.VERSION.eq("001")).fetchOne();
                assertNotNull(history);
                assertEquals("001", history.getVersion());
                assertNotNull(history.getChecksum());
                assertTrue(history.getSuccess());
                assertEquals(12, dsl.selectCount().from(FLYWAY_SCHEMA_HISTORY).fetchOne(0, int.class));

                dsl.execute("CREATE TEMP TABLE persistence_probe (id UUID PRIMARY KEY, observed_at TIMESTAMPTZ NOT NULL, precise_value NUMERIC NOT NULL) ON COMMIT PRESERVE ROWS");
                var transactions = new TransactionTemplate(
                        new DataSourceTransactionManager(new SingleConnectionDataSource(connection, true)));
                var moment = Instant.parse("2026-10-02T01:02:03.123456Z");
                var precise = new BigDecimal("12345678901234567890.12345678901234567890");
                var table = DSL.table(DSL.name("persistence_probe"));
                var id = DSL.field(DSL.name("id"), java.util.UUID.class);
                var observedAt = DSL.field(DSL.name("observed_at"), OffsetDateTime.class);
                var preciseValue = DSL.field(DSL.name("precise_value"), BigDecimal.class);
                var committedId = java.util.UUID.randomUUID();
                transactions.executeWithoutResult(status -> dsl.insertInto(table)
                        .columns(id, observedAt, preciseValue)
                        .values(committedId, OffsetDateTime.ofInstant(moment, ZoneOffset.UTC), precise)
                        .execute());
                var committed = dsl.select(observedAt, preciseValue).from(table).where(id.eq(committedId)).fetchOne();
                assertNotNull(committed);
                assertEquals(moment, committed.get(observedAt).toInstant());
                assertEquals(precise, committed.get(preciseValue));

                var rolledBackId = java.util.UUID.randomUUID();
                transactions.executeWithoutResult(status -> {
                    dsl.insertInto(table).columns(id, observedAt, preciseValue)
                            .values(rolledBackId, OffsetDateTime.ofInstant(moment, ZoneOffset.UTC), precise)
                            .execute();
                    status.setRollbackOnly();
                });
                assertEquals(0, dsl.fetchCount(table, id.eq(rolledBackId)));
                assertEquals(1, dsl.fetchCount(table));
            }
        }
    }
}
