package org.betonquest.betonquest.server.testing;

import java.nio.file.Path;
import java.time.Duration;
import java.util.Objects;

/** Resolves the test target and local Paper server settings. */
public final class PaperServerSettings {

    /** Target value for a locally managed Paper process. */
    public static final String LOCAL_TARGET = "local";

    /** Target value for an externally managed Paper process. */
    public static final String EXTERNAL_TARGET = "external";

    private PaperServerSettings() {
    }

    /** Returns the configured target name. */
    public static String target() {
        return property("paper.it.target", LOCAL_TARGET);
    }

    /** Returns whether the configured target is local. */
    public static boolean isLocal() {
        return LOCAL_TARGET.equals(target());
    }

    /** Returns whether the configured target is external. */
    public static boolean isExternal() {
        return EXTERNAL_TARGET.equals(target());
    }

    /** Returns the configured operation timeout. */
    public static Duration timeout() {
        return Duration.ofSeconds(Long.parseLong(property("paper.it.timeout-seconds", "180")));
    }

    /** Returns the isolated local Paper directory. */
    public static Path serverDirectory() {
        final String value = property("paper.it.server-directory", "");
        if (value.isBlank()) {
            throw new IllegalArgumentException("paper.it.server-directory must be configured");
        }
        return Path.of(value).toAbsolutePath().normalize();
    }

    /** Returns a required artifact path from a Maven system property. */
    public static Path requiredPath(final String key) {
        final String value = property(key, "");
        if (value.isBlank()) {
            throw new IllegalArgumentException(key + " must be configured");
        }
        return Path.of(value);
    }

    /** Returns the configured Java executable or the current runtime's executable. */
    public static String javaExecutable() {
        final String configured = property("paper.it.java", "");
        if (!configured.isBlank()) {
            return configured;
        }
        final String executable = System.getProperty("os.name").startsWith("Windows") ? "java.exe" : "java";
        return Path.of(System.getProperty("java.home"), "bin", executable).toString();
    }

    /** Returns a system property or its fallback value. */
    public static String property(final String name, final String fallback) {
        return Objects.requireNonNullElse(System.getProperty(name), fallback);
    }
}