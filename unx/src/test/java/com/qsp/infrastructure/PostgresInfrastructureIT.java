package com.qsp.infrastructure;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.sql.DriverManager;
import org.flywaydb.core.Flyway;
import org.junit.jupiter.api.Test;
import org.testcontainers.containers.PostgreSQLContainer;

class PostgresInfrastructureIT {

    @Test
    void postgres18AcceptsConnectionsAndFlyway() throws Exception {
        try (var postgres = new PostgreSQLContainer<>("postgres:18.6")) {
            postgres.start();

            var flyway = Flyway.configure()
                    .dataSource(postgres.getJdbcUrl(), postgres.getUsername(), postgres.getPassword())
                    .locations("classpath:db/migration")
                    .load();
            flyway.migrate();

            try (var connection = DriverManager.getConnection(
                            postgres.getJdbcUrl(), postgres.getUsername(), postgres.getPassword());
                    var statement = connection.createStatement();
                    var result = statement.executeQuery("SHOW server_version")) {
                assertTrue(result.next());
                assertTrue(result.getString(1).startsWith("18."));
            }
        }
    }
}
