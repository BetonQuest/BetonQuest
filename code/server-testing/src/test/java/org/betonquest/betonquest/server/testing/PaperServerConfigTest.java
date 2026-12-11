package org.betonquest.betonquest.server.testing;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.nio.file.Path;
import java.time.Duration;
import java.util.List;
import java.util.Properties;

import static org.junit.jupiter.api.Assertions.*;

class PaperServerConfigTest {

    private Properties properties;

    @BeforeEach
    void setUp() {
        properties = new Properties();
        properties.setProperty("paper.it.server-directory", "server");
        properties.setProperty("paper.it.plugin-jar", "BetonQuest.jar");
        properties.setProperty("paper.it.harness-jar", "harness.jar");
        properties.setProperty("paper.it.java", "");
        properties.setProperty("user.home", "home");
        properties.setProperty("java.home", "jdk");
        properties.setProperty("os.name", "Linux");
    }

    @Test
    @SuppressWarnings("PMD.UnitTestContainsTooManyAsserts")
    void defaults_are_used_for_missing_or_blank_properties() {
        final PaperServerConfig config = PaperServerConfig.fromProperties(properties);

        assertEquals("1.18.2", config.minecraftVersion(), "Default version should be used");
        assertEquals("", config.build(), "Latest build should be used");
        assertEquals(Duration.ofSeconds(180), config.timeout(), "Default timeout should be used");
        assertEquals(Path.of("home", ".cache", "betonquest-paper").toAbsolutePath(), config.cacheDirectory(),
                "Default cache should be in the user home");
        assertEquals(Path.of("jdk", "bin", "java").toString(), config.javaExecutable(),
                "Current JVM should be used");
        assertTrue(config.jvmArgs().contains("-Xmx1G"), "Default JVM arguments should be used");
        assertNull(config.fixturesDirectory(), "No fixtures should be used by default");
    }

    @Test
    void configured_values_are_used() {
        properties.setProperty("paper.it.minecraft-version", "newest");
        properties.setProperty("paper.it.build", " 60 ");
        properties.setProperty("paper.it.timeout-seconds", "30");
        properties.setProperty("paper.it.java", "/opt/jdk25/bin/java");
        properties.setProperty("paper.it.jvm-args", " -Xmx2G  -Dfoo=bar ");
        properties.setProperty("paper.it.fixtures-directory", "fixtures");

        final PaperServerConfig config = PaperServerConfig.fromProperties(properties);

        assertEquals(new PaperServerConfig("newest", "60", Duration.ofSeconds(30),
                Path.of("server").toAbsolutePath(), config.cacheDirectory(), Path.of("BetonQuest.jar"),
                Path.of("harness.jar"), Path.of("fixtures"), "/opt/jdk25/bin/java",
                List.of("-Xmx2G", "-Dfoo=bar")), config, "Configured values should be used");
    }

    @ParameterizedTest
    @ValueSource(strings = {"paper.it.server-directory", "paper.it.plugin-jar", "paper.it.harness-jar"})
    void missing_required_path_is_rejected(final String key) {
        properties.remove(key);

        assertThrows(IllegalArgumentException.class, () -> PaperServerConfig.fromProperties(properties),
                "Missing " + key + " should be rejected");
    }

    @ParameterizedTest
    @ValueSource(strings = {"abc", "0", "-5"})
    void invalid_timeout_is_rejected(final String timeout) {
        properties.setProperty("paper.it.timeout-seconds", timeout);

        assertThrows(IllegalArgumentException.class, () -> PaperServerConfig.fromProperties(properties),
                "Invalid timeout should be rejected");
    }
}
