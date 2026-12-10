package org.betonquest.betonquest.server.testing;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;
import java.util.Objects;
import java.util.Properties;

/**
 * Reads and writes files for the isolated local Paper server.
 */
public final class PaperServerFiles {

    /**
     * PID file of the local Paper process.
     */
    public static final String SERVER_PID_FILE = "server.pid";

    /**
     * PID file of the spawned lifecycle controller.
     */
    public static final String CONTROLLER_PID_FILE = "controller.pid";

    /**
     * File used to cancel local Paper startup.
     */
    public static final String STOP_REQUEST_FILE = "stop.request";

    /**
     * File containing a local Paper lifecycle startup error.
     */
    public static final String CONTROLLER_ERROR_FILE = "controller.error";

    /**
     * File containing non-sensitive local controller messages.
     */
    public static final String CONTROLLER_LOG_FILE = "controller.log";

    /**
     * Paper server output redirected by the local process manager.
     */
    public static final String SERVER_LOG_FILE = "server.log";

    private PaperServerFiles() {
    }

    /**
     * Writes Paper's local-only server properties and accepted EULA file.
     */
    public static void writeServerConfiguration(final Path directory) throws IOException {
        Files.writeString(directory.resolve("eula.txt"), "eula=true\n");
        final Properties server = new Properties();
        server.setProperty("server-ip", InetAddress.getLoopbackAddress().getHostAddress());
        server.setProperty("server-port", Integer.toString(availablePort()));
        server.setProperty("online-mode", "false");
        server.setProperty("enable-rcon", "false");
        server.setProperty("max-players", "1");
        server.setProperty("view-distance", "2");
        server.setProperty("simulation-distance", "2");
        server.setProperty("spawn-protection", "0");
        server.setProperty("motd", "BetonQuest Paper Integration Test");
        try (OutputStream output = Files.newOutputStream(directory.resolve("server.properties"))) {
            server.store(output, null);
        }
    }

    /**
     * Reads a Java properties file.
     */
    public static Properties loadProperties(final Path file) throws IOException {
        final Properties properties = new Properties();
        try (InputStream input = Files.newInputStream(file)) {
            properties.load(input);
        }
        return properties;
    }

    /**
     * Copies a required plugin artifact into the local server.
     */
    public static void copyPlugin(final Path source, final Path destination) throws IOException {
        if (!Files.isRegularFile(source)) {
            throw new IOException("Required Paper test plugin artifact was not found: " + source);
        }
        Files.copy(source, destination, StandardCopyOption.REPLACE_EXISTING);
    }

    /**
     * Deletes local configuration files after server shutdown.
     */
    public static void clearLocalConfiguration(final Path directory) throws IOException {
        Files.deleteIfExists(directory.resolve("connection.properties"));
        Files.deleteIfExists(directory.resolve("server.properties"));
    }

    /**
     * Records a lifecycle startup error.
     */
    public static void recordControllerFailure(final Path directory, final Throwable exception) throws IOException {
        final String message = exception.getClass().getName() + ": " + Objects.toString(exception.getMessage(), "");
        Files.writeString(directory.resolve(CONTROLLER_ERROR_FILE), message);
        recordControllerMessage(directory, message);
    }

    /**
     * Appends a non-sensitive message to the local lifecycle log.
     */
    public static void recordControllerMessage(final Path directory, final String message) throws IOException {
        Files.writeString(directory.resolve(CONTROLLER_LOG_FILE), message + System.lineSeparator(),
                StandardOpenOption.CREATE, StandardOpenOption.APPEND);
    }

    /**
     * Returns an available loopback port.
     */
    public static int availablePort() throws IOException {
        try (ServerSocket socket = new ServerSocket(0, 0, InetAddress.getLoopbackAddress())) {
            return socket.getLocalPort();
        }
    }
}
