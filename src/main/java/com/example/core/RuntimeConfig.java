package com.example.core;

import java.io.IOException;
import java.io.InputStream;
import java.net.URISyntaxException;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

/**
 * Manages user-editable files kept beside the executable application.
 *
 * <p>When the application runs from a JAR, configuration is stored in the
 * {@code CONF} directory beside that JAR. During development, it is stored
 * beside the project working directory. {@code -Dgkzx.app.home=/path} can be
 * used to override the location explicitly.</p>
 */
public final class RuntimeConfig {
    public static final String CONFIG_DIRECTORY = "CONF";
    private static final String APP_HOME_PROPERTY = "gkzx.app.home";

    private RuntimeConfig() {
    }

    /** Returns the directory that contains the application's editable files. */
    public static Path getConfigDirectory() throws IOException {
        Path directory = getApplicationDirectory().resolve(CONFIG_DIRECTORY).normalize();
        Files.createDirectories(directory);
        return directory;
    }

    /** Returns a path inside {@value #CONFIG_DIRECTORY}, rejecting unsafe relative paths. */
    public static Path getConfigFile(String relativePath) throws IOException {
        Path relative = Path.of(relativePath).normalize();
        if (relative.isAbsolute() || relative.startsWith("..")) {
            throw new IllegalArgumentException("配置文件路径必须位于 " + CONFIG_DIRECTORY + " 目录中: " + relativePath);
        }
        Path file = getConfigDirectory().resolve(relative).normalize();
        Files.createDirectories(file.getParent());
        return file;
    }

    /**
     * Returns the external configuration file. A bundled default is copied only
     * when that external file does not exist, so user changes are never replaced.
     */
    public static Path ensureBundledDefault(String relativePath, String resourcePath) throws IOException {
        Path configFile = getConfigFile(relativePath);
        if (Files.exists(configFile)) {
            if (!Files.isRegularFile(configFile)) {
                throw new IOException("配置路径不是普通文件: " + configFile);
            }
            return configFile;
        }

        // Preserve configurations created by releases that used a lowercase conf directory.
        Path legacyFile = getApplicationDirectory().resolve("conf")
                .resolve(Path.of(relativePath).normalize()).normalize();
        if (!legacyFile.equals(configFile) && Files.isRegularFile(legacyFile)) {
            Files.copy(legacyFile, configFile, StandardCopyOption.REPLACE_EXISTING);
            System.out.println("已迁移旧版配置: " + configFile.toAbsolutePath());
            return configFile;
        }

        try (InputStream input = RuntimeConfig.class.getResourceAsStream(resourcePath)) {
            if (input == null) {
                throw new IOException("JAR 中缺少默认配置资源: " + resourcePath);
            }
            Files.copy(input, configFile, StandardCopyOption.REPLACE_EXISTING);
            System.out.println("已初始化默认配置: " + configFile.toAbsolutePath());
        }
        return configFile;
    }

    /** Writes text through a temporary file to avoid leaving a half-written configuration. */
    public static void writeUtf8Atomically(Path target, String content) throws IOException {
        Files.createDirectories(target.getParent());
        Path temporary = Files.createTempFile(target.getParent(), target.getFileName().toString(), ".tmp");
        try {
            Files.writeString(temporary, content, StandardCharsets.UTF_8);
            try {
                Files.move(temporary, target, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
            } catch (AtomicMoveNotSupportedException e) {
                Files.move(temporary, target, StandardCopyOption.REPLACE_EXISTING);
            }
        } finally {
            Files.deleteIfExists(temporary);
        }
    }

    private static Path getApplicationDirectory() {
        String configuredHome = System.getProperty(APP_HOME_PROPERTY);
        if (configuredHome != null && !configuredHome.isBlank()) {
            return Path.of(configuredHome).toAbsolutePath().normalize();
        }

        try {
            Path codeLocation = Path.of(RuntimeConfig.class.getProtectionDomain()
                    .getCodeSource().getLocation().toURI());
            if (Files.isRegularFile(codeLocation)) {
                Path parent = codeLocation.getParent();
                if (parent != null) {
                    return parent;
                }
            }
        } catch (URISyntaxException | SecurityException ignored) {
            // Fall through to the working directory when the runtime location is unavailable.
        }
        return Path.of(System.getProperty("user.dir")).toAbsolutePath().normalize();
    }
}
