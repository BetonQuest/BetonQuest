package org.betonquest.betonquest.server.testing;

import org.betonquest.betonquest.server.testing.runner.ServerRunReport;
import org.junit.jupiter.api.extension.AfterAllCallback;
import org.junit.jupiter.api.extension.BeforeAllCallback;
import org.junit.jupiter.api.extension.ExtensionContext;
import org.junit.jupiter.api.extension.ParameterContext;
import org.junit.jupiter.api.extension.ParameterResolutionException;
import org.junit.jupiter.api.extension.ParameterResolver;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Starts a Paper server for a test class, waits for its server-side test report and stops it afterwards.
 * Test methods receive the {@link ServerRunReport} as parameter.
 */
public final class PaperServerExtension implements BeforeAllCallback, AfterAllCallback, ParameterResolver {

    /**
     * Namespace of the values stored by this extension.
     */
    private static final ExtensionContext.Namespace NAMESPACE =
            ExtensionContext.Namespace.create(PaperServerExtension.class);

    /**
     * Creates the extension.
     */
    public PaperServerExtension() {
    }

    @Override
    @SuppressWarnings("PMD.CloseResource")
    public void beforeAll(final ExtensionContext context) throws Exception {
        final PaperServerConfig config = PaperServerConfig.fromSystemProperties();
        final Path serverJar = new PaperDownloader(new HttpTransport(), config.cacheDirectory())
                .resolve(config.minecraftVersion(), config.build());
        Files.createDirectories(config.serverDirectory());
        final ServerWorkspace workspace = new ServerWorkspace(config.serverDirectory());
        workspace.prepare(config.pluginJar(), config.harnessJar(), config.fixturesDirectory());
        final ExtensionContext.Store store = context.getStore(NAMESPACE);
        final PaperServerProcess process = PaperServerProcess.start(config, serverJar, workspace);
        store.put(PaperServerProcess.class, process);
        try {
            store.put(ServerRunReport.class, process.awaitReport());
        } catch (final IOException | InterruptedException | IllegalArgumentException exception) {
            try {
                process.close();
            } catch (final IOException closeException) {
                exception.addSuppressed(closeException);
            }
            store.remove(PaperServerProcess.class, PaperServerProcess.class);
            throw exception;
        }
    }

    @Override
    @SuppressWarnings("PMD.CloseResource")
    public void afterAll(final ExtensionContext context) throws IOException {
        final PaperServerProcess process = context.getStore(NAMESPACE)
                .remove(PaperServerProcess.class, PaperServerProcess.class);
        if (process != null) {
            process.close();
        }
    }

    @Override
    public boolean supportsParameter(final ParameterContext parameterContext, final ExtensionContext extensionContext) {
        return parameterContext.getParameter().getType() == ServerRunReport.class;
    }

    @Override
    public Object resolveParameter(final ParameterContext parameterContext, final ExtensionContext extensionContext) {
        final ServerRunReport report = extensionContext.getStore(NAMESPACE).get(ServerRunReport.class,
                ServerRunReport.class);
        if (report == null) {
            throw new ParameterResolutionException("The Paper server did not provide a test report");
        }
        return report;
    }
}
