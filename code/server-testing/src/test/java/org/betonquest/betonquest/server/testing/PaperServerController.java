package org.betonquest.betonquest.server.testing;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.NoSuchAlgorithmException;
import java.time.Duration;
import java.util.Optional;
import java.util.concurrent.locks.LockSupport;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Controls the isolated Paper process used by the Failsafe profile.
 */
public final class PaperServerController {

    /**
     * Finds the first structured result line in the local server output.
     */
    private static final Pattern RESULT_PATTERN = Pattern.compile(
            "PAPER_IT_RESULT status=(?:passed|failed) found=\\d+ succeeded=\\d+ failed=\\d+ skipped=\\d+");

    /**
     * Number of arguments accepted by the lifecycle command.
     */
    private static final int OPERATION_ARGUMENT_COUNT = 1;

    private PaperServerController() {
    }

    /**
     * Runs the requested Paper lifecycle operation.
     */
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

    /**
     * Waits for the local server process to publish a structured JUnit result.
     */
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

    /**
     * Waits for the Paper plugin to shut down its local server after the tests finish.
     */
    public static void awaitLocalShutdown(final Duration timeout) throws IOException, InterruptedException {
        final Path pidFile = PaperServerSettings.serverDirectory().resolve(PaperServerFiles.SERVER_PID_FILE);
        final long deadline = System.nanoTime() + timeout.toNanos();
        final PaperProcessState processState = new PaperProcessState();
        while (System.nanoTime() < deadline) {
            if (!Files.exists(pidFile)) {
                return;
            }
            final Optional<ProcessHandle> process = processState.processFromFile(pidFile);
            if (process.isEmpty() || !process.get().isAlive()) {
                return;
            }
            LockSupport.parkNanos(Duration.ofMillis(250).toNanos());
        }
        throw new IOException("Timed out waiting for the local Paper server to shut down");
    }
}
