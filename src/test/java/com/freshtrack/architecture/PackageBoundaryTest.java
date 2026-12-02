package com.freshtrack.architecture;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Keeps the package boundaries agreed in CONTRIBUTING.md.
 * If this fails, use SimulationEngine (or add a method to it) instead of importing the class.
 */
class PackageBoundaryTest {

    private static final Path SRC = Path.of("src/main/java/com/freshtrack");

    @Test
    void uiUsesOnlySimulationPackage() throws IOException {
        assertNoImports("ui", "com.freshtrack.model", "com.freshtrack.data");
    }

    @Test
    void modelDoesNotDependOnOuterLayers() throws IOException {
        assertNoImports("model", "com.freshtrack.simulation", "com.freshtrack.data", "com.freshtrack.ui");
    }

    @Test
    void simulationAndDataDoNotUseUi() throws IOException {
        assertNoImports("simulation", "com.freshtrack.ui", "javafx");
        assertNoImports("data", "com.freshtrack.ui", "javafx");
    }

    private static void assertNoImports(String pkgDir, String... forbidden) throws IOException {
        try (Stream<Path> files = Files.walk(SRC.resolve(pkgDir))) {
            for (Path file : files.filter(p -> p.toString().endsWith(".java")).toList()) {
                List<String> lines = Files.readAllLines(file);
                for (String line : lines) {
                    String l = line.trim();
                    for (String f : forbidden) {
                        assertTrue(!(l.startsWith("import " + f) || l.startsWith("import static " + f)),
                                file + " must not import " + f + " (found: " + l + ")");
                    }
                }
            }
        }
    }
}
