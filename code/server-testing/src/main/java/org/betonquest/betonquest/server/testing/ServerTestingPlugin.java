package org.betonquest.betonquest.server.testing;

import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.plugin.java.JavaPlugin;
import org.junit.platform.commons.PreconditionViolationException;
import org.junit.platform.engine.TestEngine;
import org.junit.platform.launcher.Launcher;
import org.junit.platform.launcher.LauncherDiscoveryRequest;
import org.junit.platform.launcher.core.LauncherConfig;
import org.junit.platform.launcher.core.LauncherDiscoveryRequestBuilder;
import org.junit.platform.launcher.core.LauncherFactory;
import org.junit.platform.launcher.listeners.SummaryGeneratingListener;

import java.util.Objects;
import java.util.ServiceConfigurationError;
import java.util.ServiceLoader;
import java.util.logging.Level;

import static org.junit.platform.engine.discovery.DiscoverySelectors.selectClass;

/**
 * Paper companion plugin that runs server-side JUnit tests.
 */
public final class ServerTestingPlugin extends JavaPlugin {

    /**
     * Number of arguments used by a leaf command.
     */
    private static final int SINGLE_ARGUMENT_COUNT = 1;

    /**
     * Tracks whether the JUnit suite is currently executing.
     */
    private boolean running;

    /**
     * Holds the most recent structured JUnit result.
     */
    private String lastResult = "PAPER_IT_STATUS status=idle";

    /**
     * Creates the server testing plugin.
     */
    public ServerTestingPlugin() {
        super();
    }

    @Override
    public void onEnable() {
        Objects.requireNonNull(getCommand("bqserver-test")).setExecutor(this);
        getLogger().info("PAPER_IT_READY betonquest=" + Bukkit.getPluginManager().isPluginEnabled("BetonQuest"));
        getServer().getScheduler().runTask(this, () -> runTests(getServer().getConsoleSender()));
    }

    @Override
    public boolean onCommand(final CommandSender sender, final Command command, final String label, final String[] args) {
        if (args.length >= SINGLE_ARGUMENT_COUNT && "ready".equalsIgnoreCase(args[0])) {
            sender.sendMessage("PAPER_IT_READY betonquest=" + Bukkit.getPluginManager().isPluginEnabled("BetonQuest"));
            if (args.length == SINGLE_ARGUMENT_COUNT) {
                sender.sendMessage(lastResult);
                return true;
            }
            if (args.length == 2 && "run".equalsIgnoreCase(args[1])) {
                scheduleTests(sender);
                return true;
            }
            sender.sendMessage("Usage: /bqserver-test ready [run]");
            return true;
        }
        if (args.length != SINGLE_ARGUMENT_COUNT || !"run".equalsIgnoreCase(args[0])) {
            sender.sendMessage("Usage: /bqserver-test ready [run]");
            return true;
        }

        scheduleTests(sender);
        return true;
    }

    private void scheduleTests(final CommandSender sender) {
        if (running) {
            sender.sendMessage("PAPER_IT_STATUS status=running");
            return;
        }
        running = true;
        lastResult = "PAPER_IT_STATUS status=running";
        sender.sendMessage(lastResult);
        getServer().getScheduler().runTask(this, () -> runTests(sender));
    }

    private void runTests(final CommandSender sender) {
        getLogger().info("PAPER_IT_START");
        final String result;
        try {
            result = runTests();
        } catch (final PreconditionViolationException | IllegalStateException | LinkageError
                       | ServiceConfigurationError exception) {
            getLogger().log(Level.SEVERE, "Server-side JUnit runner failed", exception);
            lastResult = "PAPER_IT_RESULT status=failed found=0 succeeded=0 failed=1 skipped=0";
            running = false;
            sender.sendMessage(lastResult);
            return;
        }
        lastResult = result;
        running = false;
        getLogger().info(result);
        sender.sendMessage(lastResult);
    }

    private String runTests() {
        final LauncherDiscoveryRequest request = LauncherDiscoveryRequestBuilder.request()
                .selectors(selectClass(PaperServerIT.class))
                .build();
        final SummaryGeneratingListener listener = new SummaryGeneratingListener();
        final TestEngine[] engines = ServiceLoader.load(TestEngine.class, getClassLoader())
                .stream()
                .map(ServiceLoader.Provider::get)
                .toArray(TestEngine[]::new);
        if (engines.length == 0) {
            throw new IllegalStateException("No JUnit TestEngine is available in the server-testing plugin");
        }
        final LauncherConfig config = LauncherConfig.builder()
                .enableTestEngineAutoRegistration(false)
                .addTestEngines(engines)
                .build();
        final Launcher launcher = LauncherFactory.create(config);
        launcher.registerTestExecutionListeners(listener);
        launcher.execute(request);

        final long found = listener.getSummary().getTestsFoundCount();
        final long succeeded = listener.getSummary().getTestsSucceededCount();
        final long failed = listener.getSummary().getTestsFailedCount();
        final long skipped = listener.getSummary().getTestsSkippedCount() + listener.getSummary().getTestsAbortedCount();
        listener.getSummary().getFailures().forEach(failure -> getLogger().severe(failure.toString()));
        final String status = found > 0 && failed == 0 && skipped == 0 ? "passed" : "failed";
        return "PAPER_IT_RESULT status=%s found=%d succeeded=%d failed=%d skipped=%d"
                .formatted(status, found, succeeded, failed, skipped);
    }
}
