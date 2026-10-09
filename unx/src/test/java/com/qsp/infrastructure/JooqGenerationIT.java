package com.qsp.infrastructure;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import org.flywaydb.core.Flyway;
import org.jooq.codegen.GenerationTool;
import org.jooq.meta.jaxb.Configuration;
import org.jooq.meta.jaxb.Database;
import org.jooq.meta.jaxb.Generate;
import org.jooq.meta.jaxb.Generator;
import org.jooq.meta.jaxb.Jdbc;
import org.jooq.meta.jaxb.Target;
import org.junit.jupiter.api.Test;
import org.testcontainers.containers.PostgreSQLContainer;

class JooqGenerationIT {

    static final String GENERATED_PACKAGE = "com.qsp.infrastructure.jooq.generated";
    private static final Path COMMITTED = Path.of("src/main/java/com/qsp/infrastructure/jooq/generated");

    @Test
    void generatedSourcesMatchFreshMigratedPostgres() throws Exception {
        try (var postgres = new PostgreSQLContainer<>("postgres:18.6")) {
            postgres.start();
            var flyway = Flyway.configure()
                    .dataSource(postgres.getJdbcUrl(), postgres.getUsername(), postgres.getPassword())
                    .locations("classpath:db/migration")
                    .load();
            assertEquals(17, flyway.migrate().migrationsExecuted);
            flyway.validate();

            Path generatedRoot = Path.of("target/jooq-consistency");
            generate(postgres, generatedRoot);
            Path generated = generatedRoot.resolve(GENERATED_PACKAGE.replace('.', '/'));
            assertTrue(Files.exists(generated));
            boolean write = Boolean.getBoolean("qsp.jooq.write");
            try (var paths = Files.walk(generated)) {
                for (Path file : paths.filter(Files::isRegularFile).toList()) {
                    Path relative = generated.relativize(file);
                    Path committed = COMMITTED.resolve(relative);
                    if (write) {
                        Files.createDirectories(committed.getParent());
                        Files.copy(file, committed, StandardCopyOption.REPLACE_EXISTING);
                    }
                    assertTrue(Files.exists(committed), "Missing generated source: " + committed);
                    assertEquals(Files.readString(committed), Files.readString(file),
                            "Regenerate jOOQ source: " + relative);
                }
            }
            try (var paths = Files.walk(COMMITTED)) {
                try (var generatedPaths = Files.walk(generated)) {
                    assertEquals(generatedPaths.filter(Files::isRegularFile).count(),
                            paths.filter(Files::isRegularFile)
                                    .filter(file -> !file.getFileName().toString().equals("package-info.java"))
                                    .count());
                }
            }
        }
    }

    private static void generate(PostgreSQLContainer<?> postgres, Path root) throws Exception {
        GenerationTool.generate(new Configuration()
                .withJdbc(new Jdbc()
                        .withDriver("org.postgresql.Driver")
                        .withUrl(postgres.getJdbcUrl())
                        .withUser(postgres.getUsername())
                        .withPassword(postgres.getPassword()))
                .withGenerator(new Generator()
                        .withName("org.jooq.codegen.JavaGenerator")
                        .withDatabase(new Database()
                                .withName("org.jooq.meta.postgres.PostgresDatabase")
                                .withInputSchema("public")
                                .withIncludes(".*"))
                        .withGenerate(new Generate()
                                .withRecords(true)
                                .withGeneratedAnnotation(false)
                                .withJavadoc(false))
                        .withTarget(new Target()
                                .withPackageName(GENERATED_PACKAGE)
                                .withDirectory(root.toString()))));
    }
}
