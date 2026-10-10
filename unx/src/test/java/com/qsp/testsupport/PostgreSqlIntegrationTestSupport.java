package com.qsp.testsupport;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import org.flywaydb.core.Flyway;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.jdbc.datasource.DriverManagerDataSource;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;

/** One migrated PostgreSQL 18 database per test JVM; committed state is cleared before each test. */
public abstract class PostgreSqlIntegrationTestSupport {
    private static final class SuiteDatabase {
        static final PostgreSQLContainer<?> POSTGRES = new PostgreSQLContainer<>("postgres:18.6")
                .withCommand("postgres", "-c", "track_commit_timestamp=on");
        static final DriverManagerDataSource SOURCE;
        static final int MIGRATIONS_EXECUTED;

        static {
            POSTGRES.start();
            SOURCE = new DriverManagerDataSource(POSTGRES.getJdbcUrl(), POSTGRES.getUsername(), POSTGRES.getPassword());
            MIGRATIONS_EXECUTED = Flyway.configure().dataSource(SOURCE).locations("classpath:db/migration")
                    .load().migrate().migrationsExecuted;
            Runtime.getRuntime().addShutdownHook(new Thread(POSTGRES::stop, "qsp-test-postgres-stop"));
        }
    }

    protected static DriverManagerDataSource postgresDataSource() {
        return SuiteDatabase.SOURCE;
    }

    protected static int postgresMigrationsExecuted() {
        return SuiteDatabase.MIGRATIONS_EXECUTED;
    }

    @DynamicPropertySource
    protected static void postgresProperties(DynamicPropertyRegistry properties) {
        properties.add("QSP_DB_URL", SuiteDatabase.POSTGRES::getJdbcUrl);
        properties.add("QSP_DB_USERNAME", SuiteDatabase.POSTGRES::getUsername);
        properties.add("QSP_DB_PASSWORD", SuiteDatabase.POSTGRES::getPassword);
    }

    @BeforeEach
    protected final void cleanPostgresBeforeTest() {
        cleanPostgres();
    }

    /** One FK-aware statement clears committed facts, including publication rows, without touching Flyway history. */
    protected static synchronized void cleanPostgres() {
        try (var connection = postgresDataSource().getConnection();
                var tables = connection.prepareStatement("SELECT tablename FROM pg_tables "
                        + "WHERE schemaname = 'public' AND tablename <> 'flyway_schema_history' "
                        + "ORDER BY tablename");
                var rows = tables.executeQuery()) {
            List<String> names = new ArrayList<>();
            while (rows.next()) {
                names.add("\"public\".\"" + rows.getString(1).replace("\"", "\"\"") + "\"");
            }
            if (!names.isEmpty()) {
                try (var truncate = connection.createStatement()) {
                    truncate.execute("TRUNCATE TABLE " + String.join(", ", names) + " RESTART IDENTITY CASCADE");
                }
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Cannot isolate PostgreSQL integration test", e);
        }
    }
}
