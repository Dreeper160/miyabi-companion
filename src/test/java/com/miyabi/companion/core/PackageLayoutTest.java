package com.miyabi.companion.core;

import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertTrue;

/** Vérifie que l'arborescence des modules M-00 à M-15 est intacte. */
class PackageLayoutTest {

    private static final Path ROOT = Path.of("src", "main", "java", "com", "miyabi", "companion");

    private static final List<String> MODULES = List.of(
            "bootstrap", "core", "profile", "persist", "sim", "mind", "projects",
            "world", "actor", "tech/api", "tech/forge", "tech/gt", "tech/ae2",
            "content", "net", "client", "compat", "api", "tools");

    @Test
    void everyModuleHasPackageInfo() {
        List<String> missing = new ArrayList<>();
        for (String module : MODULES) {
            Path directory = ROOT.resolve(module);
            if (!Files.isDirectory(directory)) {
                missing.add(module + " (dossier)");
            } else if (!Files.isRegularFile(directory.resolve("package-info.java"))) {
                missing.add(module + " (package-info.java)");
            }
        }
        assertTrue(missing.isEmpty(), "Paquets de module manquants : " + missing);
    }

    @Test
    void packageInfoNamesTheModule() {
        List<String> wrong = new ArrayList<>();
        for (String module : MODULES) {
            Path file = ROOT.resolve(module).resolve("package-info.java");
            if (!Files.isRegularFile(file)) {
                continue;
            }
            String expected = "package com.miyabi.companion." + module.replace("/", ".") + ";";
            try {
                String text = Files.readString(file);
                if (!text.contains(expected) || !text.contains("M-")) {
                    wrong.add(module);
                }
            } catch (Exception error) {
                wrong.add(module + " (" + error.getMessage() + ")");
            }
        }
        assertTrue(wrong.isEmpty(), "package-info.java incorrects : " + wrong);
    }
}
