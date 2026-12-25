package org.betonquest.betonquest.faststats;

import dev.faststats.ErrorTracker;
import dev.faststats.FastStatsContext;
import dev.faststats.Token;
import dev.faststats.bukkit.FastStatsBukkit;
import dev.faststats.data.Metric;
import org.bukkit.plugin.Plugin;

import java.util.Locale;
import java.util.Set;

/**
 * The metrics handler implementation for FastStats.
 */
public class FastStatsMetrics {

    /**
     * The error tracker to use for faststats error tracking.
     */
    private final ErrorTracker errorTracker;

    /**
     * The context instance to send metrics and tracked errors to FastStats.
     */
    private final FastStatsContext context;

    /**
     * The metrics providers to use for metrics publication.
     */
    private final Set<FastStatsMetricsProvider> providers;

    /**
     * Create a new FastStatsMetrics instance using the given metrics providers and token.
     *
     * @param plugin           the plugin instance
     * @param token            the token to use for metrics publication
     * @param metricsProviders the metrics providers to use for metrics publication
     * @param logErrors        whether to log errors
     */
    public FastStatsMetrics(final Plugin plugin, @Token final String token, final Set<FastStatsMetricsProvider> metricsProviders,
                            final boolean logErrors) {
        this.providers = metricsProviders;
        this.errorTracker = ErrorTracker.contextAware();
        configureErrorTracker();
        final FastStatsContext.Builder builder = FastStatsBukkit.builder(plugin).token(token);
        builder.metrics(factory -> {
            for (final FastStatsMetricsProvider provider : providers) {
                final Set<Metric<?>> providerMetrics = provider.getMetrics();
                providerMetrics.forEach(factory::addMetric);
                factory.onFlush(provider::metricsFlushed);
            }
            return factory.create();
        });
        if (logErrors) {
            builder.errorTrackerService(this.errorTracker);
        }
        this.context = builder.build();
    }

    private void configureErrorTracker() {
        errorTracker
                .anonymize("^[\\w-.]+@([\\w-]+\\.)+[\\w-]{2,4}$", "[[E-MAIL]]")
                .anonymize("[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}", "[[UUID]]")
                .ignoreError(OutOfMemoryError.class)
                .ignoreError(StackOverflowError.class)
                .addExclusionRule((thread, error) -> isExternalError(error));
    }

    private boolean isExternalError(final Throwable error) {
        for (final StackTraceElement element : error.getStackTrace()) {
            if (element.getClassName().startsWith("org.betonquest")) {
                return false;
            }
            final String classLoaderName = element.getClassLoaderName();
            if (classLoaderName == null) {
                continue;
            }
            if (classLoaderName.toLowerCase(Locale.ROOT).endsWith(".jar")) {
                return true;
            }
        }
        return false;
    }

    /**
     * Get the error tracker used by this metrics instance.
     *
     * @return the error tracker
     */
    public ErrorTracker getErrorTracker() {
        return errorTracker;
    }

    /**
     * Enable the metrics.
     */
    public void enable() {
        this.context.ready();
    }

    /**
     * Disable the metrics.
     */
    public void disable() {
        this.context.shutdown();
    }

    /**
     * Propagate the reload to all metrics providers.
     */
    public void reload() {
        providers.forEach(FastStatsMetricsProvider::reloadMetrics);
    }
}
