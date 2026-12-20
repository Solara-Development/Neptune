package dev.lrxh.neptune.configs;

import dev.lrxh.neptune.Neptune;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Stream;

public final class ConfigBackup {
    private static final DateTimeFormatter TIMESTAMP = DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss");

    private ConfigBackup() {
    }

    public static void backupBeforeVersionChange(Neptune plugin) {
        Path folder = plugin.getDataFolder().toPath();
        Path versionFile = folder.resolve(".version");
        String version = plugin.getDescription().getVersion();
        try {
            Files.createDirectories(folder);
            String previousVersion = Files.exists(versionFile)
                    ? Files.readString(versionFile, StandardCharsets.UTF_8).trim()
                    : "";
            if (!previousVersion.equals(version)) {
                List<Path> configs;
                try (Stream<Path> files = Files.list(folder)) {
                    configs = files.filter(file -> Files.isRegularFile(file)
                            && file.getFileName().toString().endsWith(".yml")).toList();
                }
                if (!configs.isEmpty()) {
                    Path backup = folder.resolve("backups").resolve(LocalDateTime.now().format(TIMESTAMP));
                    Files.createDirectories(backup);
                    for (Path file : configs) {
                        Files.copy(file, backup.resolve(file.getFileName()), StandardCopyOption.COPY_ATTRIBUTES);
                    }
                    plugin.getLogger().info("Backed up Neptune YAML files to " + backup);
                }
            }
            Files.writeString(versionFile, version, StandardCharsets.UTF_8);
        } catch (IOException e) {
            plugin.getLogger().warning("Could not create the Neptune configuration backup: " + e.getMessage());
        }
    }
}
