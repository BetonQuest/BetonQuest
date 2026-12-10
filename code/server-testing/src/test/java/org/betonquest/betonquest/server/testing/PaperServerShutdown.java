package org.betonquest.betonquest.server.testing;

import java.io.IOException;
import java.nio.file.Path;
import java.time.Duration;
import java.util.Optional;
import java.util.concurrent.locks.LockSupport;

/**
 * Validates and shuts down local Paper and lifecycle-controller processes.
 */
public final class PaperServerShutdown {

    /**
     * Grace period for an orderly Paper shutdown.
     */
    private static final Duration PROCESS_STOP_TIMEOUT = Duration.ofSeconds(20);

    /**
     * Grace period after requesting forced process termination.
     */
    private static final Duration PROCESS_FORCE_TIMEOUT = Duration.ofSeconds(10);

    /**
     * Maximum time to wait for the background controller to publish its process state.
     */
    private static final Duration CONTROLLER_START_TIMEOUT = Duration.ofSeconds(30);

    /**
     * Creates the local process shutdown helper.
     */
    public PaperServerShutdown() {
    }

    private static boolean stopPaperWhenExiting(final Path pidFile, final PaperProcessState processState)
            throws IOException, InterruptedException {
        final Optional<ProcessHandle> process = processState.processFromFile(pidFile);
        if (process.isEmpty() || !process.get().isAlive()) {
            return false;
        }
        if (!waitForExit(process.get(), PROCESS_STOP_TIMEOUT)) {
            stopProcess(process.get());
        }
        return true;
    }

    private static void stopProcess(final ProcessHandle process) throws IOException, InterruptedException {
        if (!process.isAlive()) {
            return;
        }
        process.destroy();
        if (waitForExit(process, PROCESS_STOP_TIMEOUT)) {
            return;
        }
        process.descendants().forEach(ProcessHandle::destroyForcibly);
        process.destroyForcibly();
        ensureExited(process, "The local Paper process could not be stopped");
    }

    private static void forceStopServer(final Path pidFile) throws IOException, InterruptedException {
        final Optional<ProcessHandle> process = new PaperProcessState().processFromFile(pidFile);
        if (process.isPresent() && process.get().isAlive()) {
            process.get().destroyForcibly();
            ensureExited(process.get(), "The local Paper process could not be stopped");
        }
    }

    private static boolean waitForExit(final ProcessHandle process, final Duration timeout)
            throws InterruptedException {
        final long deadline = System.nanoTime() + timeout.toNanos();
        while (process.isAlive() && System.nanoTime() < deadline) {
            pause(Duration.ofMillis(250));
        }
        return !process.isAlive();
    }

    private static void ensureExited(final ProcessHandle process, final String message)
            throws IOException, InterruptedException {
        if (!waitForExit(process, PROCESS_FORCE_TIMEOUT)) {
            throw new IOException(message);
        }
    }

    private static void pause(final Duration duration) {
        LockSupport.parkNanos(duration.toNanos());
    }

    /**
     * Rejects a new run if a previous local server or controller remains active.
     */
    public void validateNoExistingProcess(final Path directory) throws IOException {
        new PaperProcessState().validateNoExistingProcess(directory);
    }

    /**
     * Waits for Paper to shut down after its test run, then terminates it if necessary.
     */
    public void stopPaperWhenAvailable(final Path directory) throws IOException, InterruptedException {
        final Path pidFile = directory.resolve(PaperServerFiles.SERVER_PID_FILE);
        final long deadline = System.nanoTime() + CONTROLLER_START_TIMEOUT.toNanos();
        final PaperProcessState processState = new PaperProcessState();
        while (System.nanoTime() < deadline) {
            if (stopPaperWhenExiting(pidFile, processState) || processState.hasControllerFinished(directory)) {
                return;
            }
            pause(Duration.ofMillis(250));
        }
        forceStopServer(pidFile);
    }

    /**
     * Waits for the local lifecycle controller to finish, terminating it if necessary.
     */
    public void stopController(final Path directory) throws IOException, InterruptedException {
        final Path controllerPidFile = directory.resolve(PaperServerFiles.CONTROLLER_PID_FILE);
        final Optional<ProcessHandle> controller = new PaperProcessState().processFromFile(controllerPidFile);
        if (controller.isEmpty() || !controller.get().isAlive()) {
            return;
        }
        if (!waitForExit(controller.get(), PROCESS_FORCE_TIMEOUT)) {
            controller.get().destroyForcibly();
            ensureExited(controller.get(), "The local Paper lifecycle controller could not be stopped");
        }
    }

    /**
     * Terminates a Paper process if its plugin did not shut it down.
     */
    public void stopPaperProcess(final ProcessHandle process) throws IOException, InterruptedException {
        stopProcess(process);
    }
}
