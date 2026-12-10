package org.betonquest.betonquest.server.testing;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;

/**
 * Reads the process markers used to coordinate local Paper startup and shutdown.
 */
public final class PaperProcessState {

    /**
     * Creates the local process state reader.
     */
    public PaperProcessState() {
    }

    private static void validateProcessFile(final Path pidFile, final String message) throws IOException {
        if (!Files.exists(pidFile)) {
            return;
        }
        final long pid = Long.parseLong(Files.readString(pidFile).trim());
        if (ProcessHandle.of(pid).map(ProcessHandle::isAlive).orElse(false)) {
            throw new IOException(message);
        }
        Files.delete(pidFile);
    }

    /**
     * Rejects stale PID files that still refer to live processes.
     */
    public void validateNoExistingProcess(final Path directory) throws IOException {
        validateProcessFile(directory.resolve(PaperServerFiles.SERVER_PID_FILE),
                "A Paper process recorded by the current target directory is still running");
        validateProcessFile(directory.resolve(PaperServerFiles.CONTROLLER_PID_FILE),
                "A Paper lifecycle controller for the current target directory is still running");
    }

    /**
     * Returns whether the lifecycle controller has finished or failed.
     */
    public boolean hasControllerFinished(final Path directory) throws IOException {
        final Path controllerPidFile = directory.resolve(PaperServerFiles.CONTROLLER_PID_FILE);
        return Files.exists(directory.resolve(PaperServerFiles.CONTROLLER_ERROR_FILE)) || !Files.exists(controllerPidFile)
                || processFromFile(controllerPidFile).map(handle -> !handle.isAlive()).orElse(true);
    }

    /**
     * Reads the process handle from a PID marker.
     */
    public Optional<ProcessHandle> processFromFile(final Path pidFile) throws IOException {
        if (!Files.exists(pidFile)) {
            return Optional.empty();
        }
        return ProcessHandle.of(Long.parseLong(Files.readString(pidFile).trim()));
    }
}
