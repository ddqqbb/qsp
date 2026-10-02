package com.qsp.architecture;

import com.qsp.QspApplication;
import com.tngtech.archunit.core.importer.ImportOption;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Set;
import java.util.stream.Collectors;
import org.junit.jupiter.api.Test;
import org.springframework.modulith.core.ApplicationModules;
import org.springframework.modulith.core.Violations;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ModularityTest {

    private static final Set<String> BUSINESS_MODULES = Set.of(
            "market", "account", "portfolio", "strategy", "trading", "research",
            "backtest", "experiment", "shadow", "ai", "evolution");
    private static final Set<String> TECHNICAL_MODULES = Set.of("common", "infrastructure");
    private static final Path SOURCE_ROOT = Path.of("src/main/java/com/qsp");

    @Test
    void verifiesCurrentModuleStructure() {
        ApplicationModules.of(QspApplication.class).verify();
    }

    @Test
    void rejectsModuleCycle() {
        assertViolation("architecturefixture.cycle", "cycle");
    }

    @Test
    void rejectsCrossModuleInternalAccess() {
        assertViolation("architecturefixture.internal", "right.internal");
    }

    @Test
    void rejectsDependencyOutsideAllowedNamedInterface() {
        assertViolation("architecturefixture.namedinterface", "Allowed targets: right :: api");
    }

    private static void assertViolation(String rootPackage, String expectedFragment) {
        Violations violations = assertThrows(Violations.class, () -> ApplicationModules.of(
                rootPackage, ImportOption.Predefined.ONLY_INCLUDE_TESTS).verify());
        assertTrue(violations.hasViolations(), rootPackage);
        assertTrue(violations.getMessage().contains(expectedFragment), violations.getMessage());
    }

    @Test
    void discoversAllBusinessAndTechnicalModules() {
        var modules = ApplicationModules.of(QspApplication.class);
        var discovered = modules.stream()
                .map(module -> module.getIdentifier().toString())
                .collect(Collectors.toSet());

        assertEquals(BUSINESS_MODULES.size() + TECHNICAL_MODULES.size(), discovered.size());
        assertTrue(discovered.containsAll(BUSINESS_MODULES));
        assertTrue(discovered.containsAll(TECHNICAL_MODULES));

        for (String name : BUSINESS_MODULES) {
            var module = modules.getModuleByName(name).orElseThrow();
            assertTrue(module.getNamedInterfaces().getByName("api").isPresent(), name);
            assertFalse(module.getNamedInterfaces().getByName("internal").isPresent(), name);
        }
        assertTrue(modules.getModuleByName("common").orElseThrow()
                .getNamedInterfaces().getByName("time").isPresent());
    }

    @Test
    void businessPackageShapeIsPresent() {
        for (String name : BUSINESS_MODULES) {
            var moduleRoot = SOURCE_ROOT.resolve(name);
            assertTrue(Files.isRegularFile(moduleRoot.resolve("package-info.java")), name);
            for (String part : Set.of("api", "application", "domain", "internal")) {
                assertTrue(Files.isRegularFile(
                        moduleRoot.resolve(part).resolve("package-info.java")),
                        name + "." + part);
            }
        }
        for (String name : TECHNICAL_MODULES) {
            var moduleRoot = SOURCE_ROOT.resolve(name);
            assertTrue(Files.isRegularFile(moduleRoot.resolve("package-info.java")), name);
        }
        assertFalse(Files.exists(Path.of("src/main/java/com/ai/qsp")));
    }
}
