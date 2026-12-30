package org.betonquest.betonquest.server.testing;

import org.betonquest.betonquest.server.testing.runner.ServerRunReport;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * Running Paper server process that executes the server-side tests.
 */
public final class PaperServerProcess implements AutoCloseable {

    /**
     * Interval between checks for the report file.
     */
    private static final Duration POLL_INTERVAL = Duration.ofMillis(250);

    /**
     * Grace period for Paper to stop on its own after the report was written.
     */
    private static final Duration SHUTDOWN_TIMEOUT = Duration.ofSeconds(60);

    /**
     * Grace period after requesting process termination.
     */
    private static final Duration DESTROY_TIMEOUT = Duration.ofSeconds(20);

    /**
     * The Paper process.
     */
    private final Process process;

    /**
     * The workspace the server runs in.
     */
    private final ServerWorkspace workspace;

    /**
     * Maximum duration to wait for the report.
     */
    private final Duration timeout;

    private PaperServerProcess(final Process process, final ServerWorkspace workspace, final Duration timeout) {
        this.process = process;
        this.workspace = workspace;
        this.timeout = timeout;
    }

    /**
     * Starts Paper in the given workspace.
     *
     * @param config    the run configuration
     * @param serverJar the Paper server jar
     * @param workspace the prepared workspace
     * @return the running process
     * @throws IOException if the process could not be started
     */
    public static PaperServerProcess start(final PaperServerConfig config, final Path serverJar,
                                           final ServerWorkspace workspace) throws IOException {
        final List<String> command = new ArrayList<>();
        command.add(config.javaExecutable());
        command.addAll(config.jvmArgs());
        command.addAll(List.of("-jar", serverJar.toString(), "--nogui", "--noconsole"));
        final Process process = new ProcessBuilder(command)
                .directory(workspace.directory().toFile())
                .redirectErrorStream(true)
                .redirectOutput(workspace.logFile().toFile())
                .start();
        return new PaperServerProcess(process, workspace, config.timeout());
    }

    /**
     * Waits for the server testing plugin to write its report and for Paper to stop.
     *
     * @return the report of the server-side test run
     * @throws IOException          if Paper exits without a report, the timeout elapses or the report is invalid
     * @throws InterruptedException if the current thread is interrupted while waiting
     */
    public ServerRunReport awaitReport() throws IOException, InterruptedException {
        final Path reportFile = workspace.reportFile();
        final long deadline = System.nanoTime() + timeout.toNanos();
        while (!Files.exists(reportFile)) {
            if (!process.isAlive()) {
                throw new IOException("Paper exited with code " + process.exitValue()
                        + " before writing a test report; inspect " + workspace.logFile());
            }
            if (System.nanoTime() > deadline) {
                throw new IOException("Timed out after " + timeout.toSeconds()
                        + "s waiting for the Paper test report; inspect " + workspace.logFile());
            }
            TimeUnit.NANOSECONDS.sleep(POLL_INTERVAL.toNanos());
        }
        final ServerRunReport report = ServerRunReport.fromJson(Files.readString(reportFile));
        if (!process.waitFor(SHUTDOWN_TIMEOUT.toNanos(), TimeUnit.NANOSECONDS)) {
            close();
        }
        return report;
    }

    @Override
    @SuppressWarnings("PMD.DoNotUseThreads")
    public void close() throws IOException {
        if (!process.isAlive()) {
            return;
        }
        try {
            process.destroy();
            if (process.waitFor(DESTROY_TIMEOUT.toNanos(), TimeUnit.NANOSECONDS)) {
                return;
            }
            process.descendants().forEach(ProcessHandle::destroyForcibly);
            process.destroyForcibly();
            if (!process.waitFor(DESTROY_TIMEOUT.toNanos(), TimeUnit.NANOSECONDS)) {
                throw new IOException("The Paper process " + process.pid() + " could not be stopped");
            }
        } catch (final InterruptedException exception) {
            process.destroyForcibly();
            Thread.currentThread().interrupt();
            throw new IOException("Interrupted while stopping the Paper process", exception);
        }
    }
}
