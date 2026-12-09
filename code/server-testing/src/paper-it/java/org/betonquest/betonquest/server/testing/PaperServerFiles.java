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
import java.security.SecureRandom;
import java.util.HexFormat;
import java.util.Objects;
import java.util.Properties;

/** Reads and writes files for the isolated local Paper server. */
public final class PaperServerFiles {

    /** PID file of the local Paper process. */
    public static final String SERVER_PID_FILE = "server.pid";

    /** PID file of the spawned lifecycle controller. */
    public static final String CONTROLLER_PID_FILE = "controller.pid";

    /** File used to request orderly controller shutdown. */
    public static final String STOP_REQUEST_FILE = "stop.request";

    /** File containing the local RCON connection parameters. */
    public static final String CONNECTION_FILE = "connection.properties";

    /** File containing a local Paper lifecycle startup error. */
    public static final String CONTROLLER_ERROR_FILE = "controller.error";

    /** File containing non-sensitive local controller messages. */
    public static final String CONTROLLER_LOG_FILE = "controller.log";

    /** Paper server output redirected by the local process manager. */
    public static final String SERVER_LOG_FILE = "server.log";

    private PaperServerFiles() {
    }

    /** Writes Paper's local-only server properties and accepted EULA file. */
    public static void writeServerConfiguration(final Path directory, final int rconPort, final String password)
            throws IOException {
        Files.writeString(directory.resolve("eula.txt"), "eula=true\n");
        final Properties server = new Properties();
        server.setProperty("server-ip", InetAddress.getLoopbackAddress().getHostAddress());
        server.setProperty("server-port", Integer.toString(availablePort()));
        server.setProperty("online-mode", "false");
        server.setProperty("enable-rcon", "true");
        server.setProperty("rcon.port", Integer.toString(rconPort));
        server.setProperty("rcon.password", password);
        server.setProperty("max-players", "1");
        server.setProperty("view-distance", "2");
        server.setProperty("simulation-distance", "2");
        server.setProperty("spawn-protection", "0");
        server.setProperty("motd", "BetonQuest Paper Integration Test");
        try (OutputStream output = Files.newOutputStream(directory.resolve("server.properties"))) {
            server.store(output, null);
        }
    }

    /** Writes local RCON credentials for the lifecycle and result readers. */
    public static void writeConnection(final Path directory, final RconClient.Endpoint endpoint) throws IOException {
        final Properties properties = new Properties();
        properties.setProperty("host", endpoint.host());
        properties.setProperty("port", Integer.toString(endpoint.port()));
        properties.setProperty("password", endpoint.password());
        try (OutputStream output = Files.newOutputStream(directory.resolve(CONNECTION_FILE))) {
            properties.store(output, null);
        }
    }

    /** Reads the local RCON endpoint. */
    public static RconClient.Endpoint readConnection(final Path directory) throws IOException {
        final Properties properties = loadProperties(directory.resolve(CONNECTION_FILE));
        return new RconClient.Endpoint(properties.getProperty("host"), Integer.parseInt(properties.getProperty("port")),
                properties.getProperty("password"));
    }

    /** Reads a Java properties file. */
    public static Properties loadProperties(final Path file) throws IOException {
        final Properties properties = new Properties();
        try (InputStream input = Files.newInputStream(file)) {
            properties.load(input);
        }
        return properties;
    }

    /** Copies a required plugin artifact into the local server. */
    public static void copyPlugin(final Path source, final Path destination) throws IOException {
        if (!Files.isRegularFile(source)) {
            throw new IOException("Required Paper test plugin artifact was not found: " + source);
        }
        Files.copy(source, destination, StandardCopyOption.REPLACE_EXISTING);
    }

    /** Deletes local files containing credentials after server shutdown. */
    public static void clearLocalSecrets(final Path directory) throws IOException {
        Files.deleteIfExists(directory.resolve(CONNECTION_FILE));
        Files.deleteIfExists(directory.resolve("server.properties"));
    }

    /** Records a lifecycle startup error without exposing credentials. */
    public static void recordControllerFailure(final Path directory, final Throwable exception) throws IOException {
        final String message = exception.getClass().getName() + ": " + Objects.toString(exception.getMessage(), "");
        Files.writeString(directory.resolve(CONTROLLER_ERROR_FILE), message);
        recordControllerMessage(directory, message);
    }

    /** Appends a non-sensitive message to the local lifecycle log. */
    public static void recordControllerMessage(final Path directory, final String message) throws IOException {
        Files.writeString(directory.resolve(CONTROLLER_LOG_FILE), message + System.lineSeparator(),
                StandardOpenOption.CREATE, StandardOpenOption.APPEND);
    }

    /** Returns an available loopback port. */
    public static int availablePort() throws IOException {
        try (ServerSocket socket = new ServerSocket(0, 0, InetAddress.getLoopbackAddress())) {
            return socket.getLocalPort();
        }
    }

    /** Generates a random local-only RCON password. */
    public static String createPassword() {
        final byte[] password = new byte[24];
        new SecureRandom().nextBytes(password);
        return HexFormat.of().formatHex(password);
    }
}