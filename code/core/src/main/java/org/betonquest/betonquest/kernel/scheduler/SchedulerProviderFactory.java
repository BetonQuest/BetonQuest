package org.betonquest.betonquest.kernel.scheduler;

import org.betonquest.betonquest.api.scheduler.FoliaCompatibility;

import java.util.function.Predicate;
import java.util.function.Supplier;

/**
 * Selects the {@link FoliaCompatibility} of the running server and wraps it in a {@link SchedulerProvider}.
 * <p>
 * A server is Folia when the Folia region class is present. The Folia module is only created in that case, so its
 * Folia API classes are never loaded on other servers.
 */
public final class SchedulerProviderFactory {

    /**
     * Class present only on Folia servers, used to select the Folia module.
     */
    public static final String FOLIA_CLASS = "io.papermc.paper.threadedregions.RegionizedServer";

    /**
     * Probes whether a class is present on the classpath.
     */
    private final Predicate<String> classPresent;

    /**
     * Creates the Folia module backend, only called on Folia servers.
     */
    private final Supplier<FoliaCompatibility> foliaSupplier;

    /**
     * Creates the default Bukkit backend, called on all other servers.
     */
    private final Supplier<FoliaCompatibility> bukkitSupplier;

    /**
     * Creates a factory.
     *
     * @param classPresent probes whether a class is present on the classpath
     * @param foliaSupplier creates the Folia backend, called only when Folia is detected
     * @param bukkitSupplier creates the default backend, called when Folia is not detected
     */
    public SchedulerProviderFactory(final Predicate<String> classPresent,
                                    final Supplier<FoliaCompatibility> foliaSupplier,
                                    final Supplier<FoliaCompatibility> bukkitSupplier) {
        this.classPresent = classPresent;
        this.foliaSupplier = foliaSupplier;
        this.bukkitSupplier = bukkitSupplier;
    }

    /**
     * Checks whether the Folia region class is present.
     *
     * @param classPresent probes whether a class is present on the classpath
     * @return true when the server is Folia
     */
    public static boolean isFolia(final Predicate<String> classPresent) {
        return classPresent.test(FOLIA_CLASS);
    }

    /**
     * Creates the provider for the running server.
     *
     * @return a provider backed by the Folia module on Folia, otherwise by the Bukkit default
     */
    public SchedulerProvider create() {
        final FoliaCompatibility compatibility = isFolia(classPresent) ? foliaSupplier.get() : bukkitSupplier.get();
        return new CompatibilitySchedulerProvider(compatibility);
    }
}
