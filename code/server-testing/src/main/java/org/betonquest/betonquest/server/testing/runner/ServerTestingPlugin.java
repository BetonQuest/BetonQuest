package org.betonquest.betonquest.server.testing.runner;

import org.bukkit.Bukkit;
import org.bukkit.plugin.java.JavaPlugin;
import org.junit.platform.engine.TestEngine;
import org.junit.platform.launcher.Launcher;
import org.junit.platform.launcher.LauncherDiscoveryRequest;
import org.junit.platform.launcher.core.LauncherConfig;
import org.junit.platform.launcher.core.LauncherDiscoveryRequestBuilder;
import org.junit.platform.launcher.core.LauncherFactory;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;
import java.util.ServiceConfigurationError;
import java.util.ServiceLoader;
import java.util.logging.Level;

import static org.junit.platform.engine.discovery.DiscoverySelectors.selectPackage;

/**
 * Paper companion plugin that discovers and runs server-side JUnit tests.
 */
@SuppressWarnings("PMD.DoNotUseThreads")
public final class ServerTestingPlugin extends JavaPlugin {

    /**
     * Package containing all server-side tests.
     */
    public static final String TEST_PACKAGE = "org.betonquest.betonquest.server.testing.tests";

    /**
     * Name of the plugin under test.
     */
    private static final String BETONQUEST = "BetonQuest";

    /**
     * Creates the server testing plugin.
     */
    public ServerTestingPlugin() {
        super();
    }

    @Override
    public void onEnable() {
        if (!Bukkit.getPluginManager().isPluginEnabled(BETONQUEST)) {
            getLogger().severe("BetonQuest is missing or was not enabled; skipping server-side tests");
            writeReport(new ServerRunReport(false, Bukkit.getMinecraftVersion(), List.of()));
            getServer().getScheduler().runTask(this, Bukkit::shutdown);
            return;
        }
        getServer().getScheduler().runTaskLaterAsynchronously(this, this::runServerTests, 20L);
    }

    @SuppressWarnings("PMD.AvoidCatchingGenericException")
    private void runServerTests() {
        getLogger().info("Running server-side tests from " + TEST_PACKAGE);
        final JsonReportListener listener = new JsonReportListener();
        final List<ServerTestResult> results = new ArrayList<>();
        final Thread thread = Thread.currentThread();
        final ClassLoader previousClassLoader = thread.getContextClassLoader();
        thread.setContextClassLoader(getClassLoader());
        try {
            runJUnitTests(listener);
            results.addAll(listener.results());
        } catch (final RuntimeException | LinkageError | ServiceConfigurationError exception) {
            getLogger().log(Level.SEVERE, "Server-side JUnit runner failed", exception);
            results.addAll(listener.results());
            results.add(ServerTestResult.failed("runner", "Server-side JUnit runner", exception));
        } finally {
            thread.setContextClassLoader(previousClassLoader);
            logResults(results);
            writeReport(new ServerRunReport(true, Bukkit.getMinecraftVersion(), results));
            getServer().getScheduler().runTask(this, Bukkit::shutdown);
        }
    }

    private void runJUnitTests(final JsonReportListener listener) {
        final LauncherDiscoveryRequest request = LauncherDiscoveryRequestBuilder.request()
                .selectors(selectPackage(TEST_PACKAGE))
                .build();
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
    }

    private void logResults(final List<ServerTestResult> results) {
        for (final ServerTestResult result : results) {
            if (result.status() == ServerTestResult.Status.FAILED) {
                getLogger().severe(result.displayName() + " failed: " + result.failure());
            } else {
                getLogger().info(result.displayName() + ": " + result.status());
            }
        }
    }

    private void writeReport(final ServerRunReport report) {
        final Path directory = getDataFolder().toPath();
        Path temporary = null;
        try {
            Files.createDirectories(directory);
            temporary = Files.createTempFile(directory, "result-", ".tmp");
            Files.writeString(temporary, report.toJson(), StandardCharsets.UTF_8);
            final Path target = directory.resolve(ServerRunReport.FILE_NAME);
            try {
                Files.move(temporary, target, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            } catch (final AtomicMoveNotSupportedException exception) {
                Files.move(temporary, target, StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (final IOException exception) {
            if (temporary != null) {
                try {
                    Files.deleteIfExists(temporary);
                } catch (final IOException cleanupException) {
                    exception.addSuppressed(cleanupException);
                }
            }
            getLogger().log(Level.SEVERE, "Could not write the server-side test report", exception);
        }
    }
}
