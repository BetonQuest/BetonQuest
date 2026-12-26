package org.betonquest.betonquest.server.testing;

import org.jetbrains.annotations.Nullable;

import java.nio.file.Path;
import java.time.Duration;
import java.util.Arrays;
import java.util.List;
import java.util.Properties;

/**
 * Settings of a Paper integration test run.
 *
 * @param minecraftVersion  the Minecraft version to test or {@code newest}
 * @param build             the Paper build number or an empty string for the latest stable build
 * @param timeout           the maximum duration of the server-side test run
 * @param serverDirectory   the directory the Paper server runs in
 * @param cacheDirectory    the directory Paper server jars are cached in
 * @param pluginJar         the BetonQuest plugin jar under test
 * @param harnessJar        the server testing plugin jar
 * @param fixturesDirectory the directory copied into the BetonQuest data folder before the start, if any
 * @param javaExecutable    the Java executable that runs Paper
 * @param jvmArgs           the JVM arguments for the Paper process
 */
public record PaperServerConfig(String minecraftVersion, String build, Duration timeout, Path serverDirectory,
                                Path cacheDirectory, Path pluginJar, Path harnessJar, @Nullable Path fixturesDirectory,
                                String javaExecutable, List<String> jvmArgs) {

    /**
     * Property prefix of all Paper integration test settings.
     */
    private static final String PREFIX = "paper.it.";

    /**
     * JVM arguments used when none are configured.
     */
    private static final String DEFAULT_JVM_ARGS = "-Xms512M -Xmx1G -DIReallyKnowWhatIAmDoingISwear=true";

    /**
     * Creates the configuration with an immutable copy of the JVM arguments.
     *
     * @param minecraftVersion  the Minecraft version to test or {@code newest}
     * @param build             the Paper build number or an empty string for the latest stable build
     * @param timeout           the maximum duration of the server-side test run
     * @param serverDirectory   the directory the Paper server runs in
     * @param cacheDirectory    the directory Paper server jars are cached in
     * @param pluginJar         the BetonQuest plugin jar under test
     * @param harnessJar        the server testing plugin jar
     * @param fixturesDirectory the directory copied into the BetonQuest data folder before the start, if any
     * @param javaExecutable    the Java executable that runs Paper
     * @param jvmArgs           the JVM arguments for the Paper process
     */
    public PaperServerConfig {
        jvmArgs = List.copyOf(jvmArgs);
    }

    /**
     * Reads the configuration from the system properties of the current JVM.
     *
     * @return the configuration
     */
    public static PaperServerConfig fromSystemProperties() {
        return fromProperties(System.getProperties());
    }

    /**
     * Reads the configuration from the given properties.
     *
     * @param properties the properties to read from
     * @return the configuration
     * @throws IllegalArgumentException if a required property is missing or invalid
     */
    public static PaperServerConfig fromProperties(final Properties properties) {
        final String cache = property(properties, "cache-directory");
        final Path cacheDirectory = cache.isBlank()
                ? Path.of(properties.getProperty("user.home", "."), ".cache", "betonquest-paper")
                : Path.of(cache);
        final String fixtures = property(properties, "fixtures-directory");
        final String java = property(properties, "java");
        final String jvmArgs = property(properties, "jvm-args");
        return new PaperServerConfig(
                orDefault(property(properties, "minecraft-version"), "1.18.2"),
                property(properties, "build"),
                Duration.ofSeconds(parseTimeout(orDefault(property(properties, "timeout-seconds"), "180"))),
                requiredPath(properties, "server-directory").toAbsolutePath().normalize(),
                cacheDirectory.toAbsolutePath().normalize(),
                requiredPath(properties, "plugin-jar"),
                requiredPath(properties, "harness-jar"),
                fixtures.isBlank() ? null : Path.of(fixtures),
                java.isBlank() ? currentJavaExecutable(properties) : java,
                Arrays.stream(orDefault(jvmArgs, DEFAULT_JVM_ARGS).trim().split("\\s+")).toList());
    }

    private static long parseTimeout(final String value) {
        try {
            final long seconds = Long.parseLong(value);
            if (seconds <= 0) {
                throw new IllegalArgumentException(PREFIX + "timeout-seconds must be positive");
            }
            return seconds;
        } catch (final NumberFormatException exception) {
            throw new IllegalArgumentException(PREFIX + "timeout-seconds must be a number", exception);
        }
    }

    private static Path requiredPath(final Properties properties, final String key) {
        final String value = property(properties, key);
        if (value.isBlank()) {
            throw new IllegalArgumentException(PREFIX + key + " must be configured");
        }
        return Path.of(value);
    }

    private static String currentJavaExecutable(final Properties properties) {
        final String executable = properties.getProperty("os.name", "").startsWith("Windows") ? "java.exe" : "java";
        return Path.of(properties.getProperty("java.home", ""), "bin", executable).toString();
    }

    private static String property(final Properties properties, final String key) {
        return properties.getProperty(PREFIX + key, "").trim();
    }

    private static String orDefault(final String value, final String fallback) {
        return value.isBlank() ? fallback : value;
    }
}
