package org.betonquest.betonquest.server.testing;

import org.betonquest.betonquest.server.testing.runner.ServerRunReport;
import org.jetbrains.annotations.Nullable;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Comparator;
import java.util.List;
import java.util.Properties;
import java.util.stream.Stream;

/**
 * Prepares the isolated directory a Paper integration test server runs in.
 */
public final class ServerWorkspace {

    /**
     * Name of the BetonQuest plugin.
     */
    private static final String BETONQUEST = "BetonQuest";

    /**
     * Name of the server testing plugin.
     */
    private static final String HARNESS = "BetonQuestServerTesting";

    /**
     * Root directory of the server.
     */
    private final Path root;

    /**
     * Creates a workspace for the given directory.
     *
     * @param root the root directory of the server
     */
    public ServerWorkspace(final Path root) {
        this.root = root;
    }

    private static int availablePort() throws IOException {
        try (ServerSocket socket = new ServerSocket(0, 0, InetAddress.getLoopbackAddress())) {
            return socket.getLocalPort();
        }
    }

    private static void copyPlugin(final Path source, final Path destination) throws IOException {
        if (!Files.isRegularFile(source)) {
            throw new IOException("Required Paper test plugin artifact was not found: " + source);
        }
        Files.copy(source, destination, StandardCopyOption.REPLACE_EXISTING);
    }

    private static void deleteRecursively(final Path path) throws IOException {
        if (!Files.exists(path)) {
            return;
        }
        final List<Path> paths;
        try (Stream<Path> walk = Files.walk(path)) {
            paths = walk.sorted(Comparator.reverseOrder()).toList();
        }
        for (final Path entry : paths) {
            Files.delete(entry);
        }
    }

    private static void copyRecursively(final Path source, final Path target) throws IOException {
        if (!Files.isDirectory(source)) {
            throw new IOException("Fixture directory was not found: " + source);
        }
        final List<Path> paths;
        try (Stream<Path> walk = Files.walk(source)) {
            paths = walk.toList();
        }
        for (final Path entry : paths) {
            final Path destination = target.resolve(source.relativize(entry).toString());
            if (Files.isDirectory(entry)) {
                Files.createDirectories(destination);
            } else {
                Files.copy(entry, destination, StandardCopyOption.REPLACE_EXISTING);
            }
        }
    }

    /**
     * Writes the server configuration, installs the plugins and copies the fixtures, removing state of previous runs.
     *
     * @param pluginJar  the BetonQuest plugin jar under test
     * @param harnessJar the server testing plugin jar
     * @param fixtures   the directory copied into the BetonQuest data folder, if any
     * @throws IOException if the workspace could not be prepared
     */
    public void prepare(final Path pluginJar, final Path harnessJar, @Nullable final Path fixtures) throws IOException {
        final Path plugins = pluginsDirectory();
        Files.createDirectories(plugins);
        deleteRecursively(plugins.resolve(BETONQUEST));
        deleteRecursively(plugins.resolve(HARNESS));
        Files.deleteIfExists(logFile());
        copyPlugin(pluginJar, plugins.resolve(BETONQUEST + ".jar"));
        copyPlugin(harnessJar, plugins.resolve(HARNESS + ".jar"));
        if (fixtures != null) {
            copyRecursively(fixtures, plugins.resolve(BETONQUEST));
        }
        Files.writeString(root.resolve("eula.txt"), "eula=true\n");
        Files.writeString(root.resolve("bukkit.yml"), "settings:\n  allow-end: false\n");
        writeServerProperties();
    }

    private void writeServerProperties() throws IOException {
        final Properties server = new Properties();
        server.setProperty("server-ip", InetAddress.getLoopbackAddress().getHostAddress());
        server.setProperty("server-port", Integer.toString(availablePort()));
        server.setProperty("online-mode", "false");
        server.setProperty("max-players", "1");
        server.setProperty("view-distance", "2");
        server.setProperty("simulation-distance", "2");
        server.setProperty("spawn-protection", "0");
        server.setProperty("level-type", "flat");
        server.setProperty("generate-structures", "false");
        server.setProperty("allow-nether", "false");
        server.setProperty("motd", "BetonQuest Paper Integration Test");
        try (OutputStream output = Files.newOutputStream(root.resolve("server.properties"))) {
            server.store(output, null);
        }
    }

    /**
     * Returns the root directory of the server.
     *
     * @return the server directory
     */
    public Path directory() {
        return root;
    }

    /**
     * Returns the plugins directory of the server.
     *
     * @return the plugins directory
     */
    public Path pluginsDirectory() {
        return root.resolve("plugins");
    }

    /**
     * Returns the report file written by the server testing plugin.
     *
     * @return the report file
     */
    public Path reportFile() {
        return pluginsDirectory().resolve(HARNESS).resolve(ServerRunReport.FILE_NAME);
    }

    /**
     * Returns the file the server output is redirected to.
     *
     * @return the server log file
     */
    public Path logFile() {
        return root.resolve("server.log");
    }
}
