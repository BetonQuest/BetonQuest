package org.betonquest.betonquest.server.testing;

import org.bukkit.Bukkit;
import org.bukkit.plugin.java.JavaPlugin;
import org.junit.platform.commons.PreconditionViolationException;
import org.junit.platform.engine.TestEngine;
import org.junit.platform.launcher.Launcher;
import org.junit.platform.launcher.LauncherDiscoveryRequest;
import org.junit.platform.launcher.core.LauncherConfig;
import org.junit.platform.launcher.core.LauncherDiscoveryRequestBuilder;
import org.junit.platform.launcher.core.LauncherFactory;
import org.junit.platform.launcher.listeners.SummaryGeneratingListener;

import java.util.ServiceConfigurationError;
import java.util.ServiceLoader;
import java.util.logging.Level;

import static org.junit.platform.engine.discovery.DiscoverySelectors.selectClass;

/**
 * Paper companion plugin that runs server-side JUnit tests.
 */
public final class ServerTestingPlugin extends JavaPlugin {

    /**
     * Creates the server testing plugin.
     */
    public ServerTestingPlugin() {
        super();
    }

    @Override
    public void onEnable() {
        getLogger().info("PAPER_IT_READY betonquest=" + Bukkit.getPluginManager().isPluginEnabled("BetonQuest"));
        getServer().getScheduler().runTaskLater(this, this::runServerTests, 20L);
    }

    private void runServerTests() {
        getLogger().info("PAPER_IT_START");
        try {
            getLogger().info(runJUnitTests());
        } catch (final PreconditionViolationException | IllegalStateException | LinkageError
                       | ServiceConfigurationError exception) {
            getLogger().log(Level.SEVERE, "Server-side JUnit runner failed", exception);
            getLogger().severe("PAPER_IT_RESULT status=failed found=0 succeeded=0 failed=1 skipped=0");
        } finally {
            Bukkit.shutdown();
        }
    }

    private String runJUnitTests() {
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
