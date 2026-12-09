package org.betonquest.betonquest;

import org.betonquest.betonquest.api.integration.Integration;
import org.betonquest.betonquest.api.integration.IntegrationService;
import org.betonquest.betonquest.api.integration.policy.Policy;
import org.betonquest.betonquest.api.scheduler.FoliaCompatibility;
import org.betonquest.betonquest.api.version.Version;
import org.betonquest.betonquest.compatibility.BundledCompatibility;
import org.betonquest.betonquest.faststats.FastStatsMetrics;
import org.betonquest.betonquest.folia.FoliaRegionCompatibility;
import org.betonquest.betonquest.integration.InternalBundledIntegrationService;
import org.betonquest.betonquest.kernel.ProcessorDataLoader;
import org.betonquest.betonquest.lib.integration.PluginProvider;
import org.betonquest.betonquest.lib.integration.policy.Policies;
import org.betonquest.betonquest.lib.version.BetonQuestVersion;
import org.betonquest.betonquest.mc_1_20_6.BundledMC_1_20_6;
import org.betonquest.betonquest.mc_1_21_4.BundledMC_1_21_4;
import org.betonquest.betonquest.mc_1_21_8.BundledMC_1_21_8;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.ServiceLoader;
import java.util.Set;

/**
 * Represents Multi Module Entry Point for BetonQuest plugin.
 */
@SuppressWarnings("unused")
public class BetonQuestPlugin extends BetonQuest {

    /**
     * All of those classes have to exist to determine the server software to be Paper.
     */
    public static final Set<String> PAPER_IDENTIFYING_CLASSES =
            Set.of("com.destroystokyo.paper.PaperConfig", "io.papermc.paper.configuration.Configuration");

    /**
     * The required default constructor without arguments for plugin creation.
     */
    public BetonQuestPlugin() {
        super();
    }

    @Override
    public void onEnable() {

        if (!isPaper()) {
            getLogger().severe("BetonQuest requires Paper to run!");
            getServer().getPluginManager().disablePlugin(this);
            return;
        }

        try {
            super.onEnable();
        } catch (final IllegalStateException exception) {
            log.error("Disabling BetonQuest due to an error: %s".formatted(exception.getMessage()), exception);
            getComponentLoader().getOptional(FastStatsMetrics.class)
                    .ifPresent(metrics -> metrics.getErrorTracker().trackError(exception).handled(true));
            getServer().getPluginManager().disablePlugin(this);
            return;
        }

        final IntegrationService integrationService = getServer().getServicesManager().load(IntegrationService.class);
        Objects.requireNonNull(integrationService);
        integrationService.withPolicies(Policies.minimalVanillaVersion("1.20.6")).register(this,
                () -> new BundledMC_1_20_6(this));
        integrationService.withPolicies(Policies.minimalVanillaVersion("1.21.4")).register(this,
                () -> new BundledMC_1_21_4(this));
        integrationService.withPolicies(Policies.minimalVanillaVersion("1.21.8")).register(this,
                () -> new BundledMC_1_21_8(this));
        final Policy bundledIntegrationPolicy = additionalBundledIntegrationPolicy();
        createdBundledIntegrations().forEach(integration -> integrationService.withPolicies(bundledIntegrationPolicy).register(this, () -> integration));
        new BundledCompatibility(getBetonQuestApi().loggerFactory().create(BundledCompatibility.class), getPluginConfig(), this, integrationService)
                .registerCompatiblePlugins(getServer().getServicesManager(), getComponentLoader().get(ProcessorDataLoader.class));
    }

    /**
     * Selects the Folia region scheduling backend on Folia servers. Called before the core components are loaded,
     * the default Bukkit backend is used on every other server.
     *
     * @return the Folia backend
     */
    @Override
    protected FoliaCompatibility createFoliaCompatibility() {
        return new FoliaRegionCompatibility(this, getServer());
    }

    private Policy additionalBundledIntegrationPolicy() {
        final Optional<Version> version = PluginProvider.forInstance(this).withVersionType(BetonQuestVersion.BETONQUEST_VERSION_TYPE).version();
        final boolean isValid = version.isPresent() && version.get().getNamedElement("type").map("DEV-UNOFFICIAL"::equals).orElse(false);
        return Policies.simpleCondition(() -> isValid);
    }

    private List<Integration> createdBundledIntegrations() {
        final ServiceLoader<InternalBundledIntegrationService> factories = ServiceLoader.load(InternalBundledIntegrationService.class, Thread.currentThread().getContextClassLoader());
        final List<Integration> integrations = new ArrayList<>();
        for (final InternalBundledIntegrationService factory : factories) {
            integrations.add(factory.create());
        }
        return integrations;
    }

    private boolean isPaper() {
        return PAPER_IDENTIFYING_CLASSES.stream().anyMatch(this::testClass);
    }

    private boolean testClass(final String className) {
        try {
            Class.forName(className);
            return true;
        } catch (final ClassNotFoundException exception) {
            return false;
        }
    }
}
