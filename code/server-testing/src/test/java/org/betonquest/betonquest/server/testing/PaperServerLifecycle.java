package org.betonquest.betonquest.server.testing;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.NoSuchAlgorithmException;
import java.time.Duration;
import java.util.concurrent.locks.LockSupport;

/**
 * Starts and stops the isolated Paper process for Maven Failsafe.
 */
public final class PaperServerLifecycle {

    private PaperServerLifecycle() {
    }

    /**
     * Starts the local Paper process.
     */
    public static void start() throws IOException, InterruptedException, NoSuchAlgorithmException {
        final Path directory = PaperServerSettings.serverDirectory();
        Files.createDirectories(directory);
        new PaperProcessState().validateNoExistingProcess(directory);
        Files.deleteIfExists(directory.resolve(PaperServerFiles.SERVER_LOG_FILE));
        final Path stopRequest = directory.resolve(PaperServerFiles.STOP_REQUEST_FILE);
        final Path pidFile = directory.resolve(PaperServerFiles.SERVER_PID_FILE);
        final Path controllerPidFile = directory.resolve(PaperServerFiles.CONTROLLER_PID_FILE);
        Files.deleteIfExists(directory.resolve(PaperServerFiles.CONTROLLER_ERROR_FILE));
        Files.writeString(controllerPidFile, Long.toString(ProcessHandle.current().pid()));
        try {
            if (!Files.exists(stopRequest)) {
                final Path serverJar = prepareLocalServer(directory);
                if (!Files.exists(stopRequest)) {
                    runPaper(directory, pidFile, serverJar);
                }
            }
        } catch (final IOException | InterruptedException | NoSuchAlgorithmException exception) {
            PaperServerFiles.recordControllerFailure(directory, exception);
            throw exception;
        } finally {
            Files.deleteIfExists(pidFile);
            Files.deleteIfExists(controllerPidFile);
            Files.deleteIfExists(stopRequest);
            PaperServerFiles.clearLocalConfiguration(directory);
        }
    }

    /**
     * Stops the local Paper process and its lifecycle controller.
     */
    public static void stop() throws IOException, InterruptedException {
        final Path directory = PaperServerSettings.serverDirectory();
        Files.createDirectories(directory);
        final Path stopRequest = directory.resolve(PaperServerFiles.STOP_REQUEST_FILE);
        Files.writeString(stopRequest, "stop");
        try {
            final PaperServerShutdown shutdown = new PaperServerShutdown();
            shutdown.stopPaperWhenAvailable(directory);
            shutdown.stopController(directory);
        } finally {
            Files.deleteIfExists(directory.resolve(PaperServerFiles.SERVER_PID_FILE));
            Files.deleteIfExists(directory.resolve(PaperServerFiles.CONTROLLER_PID_FILE));
            Files.deleteIfExists(stopRequest);
            PaperServerFiles.clearLocalConfiguration(directory);
        }
    }

    private static Path prepareLocalServer(final Path directory)
            throws IOException, NoSuchAlgorithmException {
        final Path pluginsDirectory = directory.resolve("plugins");
        Files.createDirectories(pluginsDirectory);
        PaperServerFiles.copyPlugin(PaperServerSettings.requiredPath("paper.it.production-jar"),
                pluginsDirectory.resolve("BetonQuest.jar"));
        PaperServerFiles.copyPlugin(PaperServerSettings.requiredPath("paper.it.harness-jar"),
                pluginsDirectory.resolve("BetonQuestServerTesting.jar"));

        final Path serverJar = PaperDownloadService.download(directory);
        PaperServerFiles.writeServerConfiguration(directory);
        return serverJar;
    }

    private static void runPaper(final Path directory, final Path pidFile, final Path serverJar)
            throws IOException, InterruptedException {
        final Process process = new ProcessBuilder(PaperServerSettings.javaExecutable(), "-Xms512M", "-Xmx1G", "-jar",
                serverJar.toString(), "--nogui", "--noconsole")
                .directory(directory.toFile())
                .redirectErrorStream(true)
                .redirectOutput(directory.resolve(PaperServerFiles.SERVER_LOG_FILE).toFile())
                .start();
        Files.writeString(pidFile, Long.toString(process.pid()));
        try {
            awaitReady(process, directory);
            process.waitFor();
        } finally {
            if (process.isAlive()) {
                PaperServerShutdown.stopProcess(process.toHandle());
            }
            Files.deleteIfExists(pidFile);
        }
    }

    private static void awaitReady(final Process process, final Path directory)
            throws IOException, InterruptedException {
        final long deadline = System.nanoTime() + PaperServerSettings.timeout().toNanos();
        final Path serverLog = directory.resolve(PaperServerFiles.SERVER_LOG_FILE);
        while (System.nanoTime() < deadline) {
            if (!process.isAlive()) {
                throw new IOException("Paper exited before plugin readiness; inspect " + serverLog);
            }
            if (Files.exists(serverLog) && Files.readString(serverLog).contains("PAPER_IT_READY betonquest=true")) {
                return;
            }
            pause(Duration.ofMillis(250));
        }
        throw new IOException("Timed out waiting for Paper test readiness; inspect " + serverLog);
    }

    private static void pause(final Duration duration) {
        LockSupport.parkNanos(duration.toNanos());
    }
}
