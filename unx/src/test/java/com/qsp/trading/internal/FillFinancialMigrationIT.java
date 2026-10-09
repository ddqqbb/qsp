package com.qsp.trading.internal;

import static org.junit.jupiter.api.Assertions.*;

import java.sql.DriverManager;
import org.flywaydb.core.Flyway;
import org.jooq.SQLDialect;
import org.jooq.impl.DSL;
import org.junit.jupiter.api.Test;
import org.testcontainers.containers.PostgreSQLContainer;

/** V015 Fill columns remain immutable while V016 adds independent application/evidence state. */
class FillFinancialMigrationIT {
    private static Flyway flyway(PostgreSQLContainer<?> postgres, String target) {
        return Flyway.configure().dataSource(postgres.getJdbcUrl(), postgres.getUsername(),
                postgres.getPassword()).locations("classpath:db/migration").target(target).load();
    }

    @Test void forwardUpgradePreservesV015FillShapeAndAddsSeparateFinancialTables() throws Exception {
        try (var postgres = new PostgreSQLContainer<>("postgres:18.6")) {
            postgres.start();
            assertEquals(15, flyway(postgres, "15").migrate().migrationsExecuted);
            try (var connection = DriverManager.getConnection(postgres.getJdbcUrl(),
                    postgres.getUsername(), postgres.getPassword())) {
                var sql = DSL.using(connection, SQLDialect.POSTGRES);
                var before = sql.fetch("""
                        SELECT column_name, data_type, numeric_precision, numeric_scale
                        FROM information_schema.columns
                        WHERE table_schema = 'public' AND table_name = 'fill_record'
                        ORDER BY ordinal_position
                        """).intoMaps();
                assertEquals(1, flyway(postgres, "16").migrate().migrationsExecuted);
                flyway(postgres, "16").validate();
                var after = sql.fetch("""
                        SELECT column_name, data_type, numeric_precision, numeric_scale
                        FROM information_schema.columns
                        WHERE table_schema = 'public' AND table_name = 'fill_record'
                        ORDER BY ordinal_position
                        """).intoMaps();
                assertEquals(before, after);
                for (var table : new String[] {"fill_financial_application",
                        "order_applied_fill_totals", "position_gross_buy_totals",
                        "fee_valuation_evidence", "entry_order_finalization"}) {
                    assertEquals(table, sql.fetchValue("SELECT to_regclass('public." + table + "')::text"));
                    assertEquals(0, sql.fetchCount(DSL.table(DSL.name(table))));
                }
                assertEquals(16, sql.fetchCount(DSL.table("flyway_schema_history")));
            }
        }
    }
}
