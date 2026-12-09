package org.betonquest.betonquest.server.testing;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.NoSuchAlgorithmException;
import java.time.Duration;
import java.util.concurrent.locks.LockSupport;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Controls the isolated Paper process used by the Failsafe profile. */
public final class PaperServerController {

    /** Finds the first structured result line in the local server output. */
    private static final Pattern RESULT_PATTERN = Pattern.compile(
            "PAPER_IT_RESULT status=(?:passed|failed) found=\\d+ succeeded=\\d+ failed=\\d+ skipped=\\d+");

    /** Number of arguments accepted by the lifecycle command. */
    private static final int OPERATION_ARGUMENT_COUNT = 1;

    private PaperServerController() {
    }

    /** Runs the requested Paper lifecycle operation. */
    public static void main(final String[] args) throws IOException, InterruptedException, NoSuchAlgorithmException {
        if (args.length != OPERATION_ARGUMENT_COUNT) {
            throw new IllegalArgumentException("Expected a Paper lifecycle operation");
        }
        switch (args[0]) {
            case "start" -> PaperServerLifecycle.start();
            case "stop" -> PaperServerLifecycle.stop();
            default -> throw new IllegalArgumentException("Unsupported Paper lifecycle operation");
        }
    }

    /** Resolves local credentials or validates the external RCON credentials. */
    public static RconClient.Endpoint connection() throws IOException, InterruptedException {
        if (PaperServerSettings.isExternal()) {
            return externalConnection();
        }
        if (!PaperServerSettings.isLocal()) {
            throw new IllegalArgumentException("paper.it.target must be local or external");
        }
        return PaperServerFiles.readConnection(awaitLocalServerDirectory());
    }

    private static RconClient.Endpoint externalConnection() {
        final String password = System.getenv("PAPER_IT_RCON_PASSWORD");
        if (password == null || password.isBlank()) {
            throw new IllegalStateException("PAPER_IT_RCON_PASSWORD must be provided for an external Paper target");
        }
        final String host = PaperServerSettings.property("paper.it.host", "");
        if (host.isBlank()) {
            throw new IllegalArgumentException("paper.it.host must be configured for an external Paper target");
        }
        return new RconClient.Endpoint(host,
                Integer.parseInt(PaperServerSettings.property("paper.it.rcon-port", "25575")), password);
    }

    private static Path awaitLocalServerDirectory() throws IOException, InterruptedException {
        final Path directory = PaperServerSettings.serverDirectory();
        final Path connectionFile = directory.resolve(PaperServerFiles.CONNECTION_FILE);
        final Path errorFile = directory.resolve(PaperServerFiles.CONTROLLER_ERROR_FILE);
        final long deadline = System.nanoTime() + PaperServerSettings.timeout().toNanos();
        while (!Files.exists(connectionFile)) {
            if (Files.exists(errorFile)) {
                throw new IOException("Paper controller failed: " + Files.readString(errorFile));
            }
            if (System.nanoTime() >= deadline) {
                throw new IOException("Paper controller did not publish its local RCON configuration");
            }
            LockSupport.parkNanos(Duration.ofMillis(250).toNanos());
        }
        return directory;
    }

    /** Waits until an external Paper target has loaded both plugins. */
    public static void awaitReady(final RconClient.Endpoint endpoint, final Duration timeout)
            throws IOException, InterruptedException {
        final long deadline = System.nanoTime() + timeout.toNanos();
        IOException lastFailure = null;
        while (System.nanoTime() < deadline) {
            try (RconClient client = new RconClient(endpoint)) {
                if (client.execute("bqserver-test ready").contains("PAPER_IT_READY betonquest=true")) {
                    return;
                }
            } catch (final IOException exception) {
                lastFailure = exception;
            }
            LockSupport.parkNanos(Duration.ofSeconds(1).toNanos());
        }
        final String detail = lastFailure == null ? "test plugins did not report readiness" : "RCON was unavailable";
        throw new IOException("Timed out waiting for Paper test readiness: " + detail, lastFailure);
    }

    /** Waits for the local server process to publish a structured JUnit result. */
    public static String awaitLocalResult(final Duration timeout) throws IOException, InterruptedException {
        final Path directory = PaperServerSettings.serverDirectory();
        final Path serverLog = directory.resolve(PaperServerFiles.SERVER_LOG_FILE);
        final long deadline = System.nanoTime() + timeout.toNanos();
        while (System.nanoTime() < deadline) {
            final Path errorFile = directory.resolve(PaperServerFiles.CONTROLLER_ERROR_FILE);
            if (Files.exists(errorFile)) {
                throw new IOException("Paper controller failed: " + Files.readString(errorFile));
            }
            if (Files.exists(serverLog)) {
                final Matcher result = RESULT_PATTERN.matcher(Files.readString(serverLog));
                if (result.find()) {
                    return result.group();
                }
            }
            LockSupport.parkNanos(Duration.ofMillis(250).toNanos());
        }
        throw new IOException("Timed out waiting for the local Paper test result; inspect " + serverLog);
    }

}