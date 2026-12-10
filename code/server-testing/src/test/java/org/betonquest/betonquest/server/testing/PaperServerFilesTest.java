package org.betonquest.betonquest.server.testing;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Path;
import java.util.Properties;

import static org.junit.jupiter.api.Assertions.*;

class PaperServerFilesTest {

    @Test
    void server_configuration_disables_rcon(@TempDir final Path directory) throws IOException {
        PaperServerFiles.writeServerConfiguration(directory);

        final Properties server = PaperServerFiles.loadProperties(directory.resolve("server.properties"));

        assertEquals("false", server.getProperty("enable-rcon"), "RCON must remain disabled on the local server");
        assertFalse(server.containsKey("rcon.port") || server.containsKey("rcon.password"),
                "No RCON connection settings should be written");
    }
}
