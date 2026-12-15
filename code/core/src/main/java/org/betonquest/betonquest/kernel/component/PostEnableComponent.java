package org.betonquest.betonquest.kernel.component;

import org.betonquest.betonquest.api.BetonQuestApiService;
import org.betonquest.betonquest.api.config.ConfigAccessor;
import org.betonquest.betonquest.api.config.quest.QuestPackageManager;
import org.betonquest.betonquest.api.dependency.DependencyProvider;
import org.betonquest.betonquest.api.profile.ProfileProvider;
import org.betonquest.betonquest.api.service.conversation.Conversations;
import org.betonquest.betonquest.api.service.instruction.Instructions;
import org.betonquest.betonquest.compatibility.Compatibility;
import org.betonquest.betonquest.data.PlayerDataStorage;
import org.betonquest.betonquest.faststats.FastStatsMetrics;
import org.betonquest.betonquest.integration.IntegrationManager;
import org.betonquest.betonquest.kernel.ProcessorDataLoader;
import org.betonquest.betonquest.lib.dependency.component.AbstractCoreComponent;
import org.betonquest.betonquest.menu.RPGMenu;
import org.betonquest.betonquest.playerhider.PlayerHider;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitScheduler;

import java.util.Set;

/**
 * The implementation of {@link AbstractCoreComponent} for functions to call post-enable.
 */
public class PostEnableComponent extends AbstractCoreComponent {

    /**
     * Create a new PostEnableComponent.q
     */
    public PostEnableComponent() {
        super();
    }

    @Override
    public Set<Class<?>> requires() {
        return Set.of(Plugin.class, BukkitScheduler.class, ConfigAccessor.class,
                Compatibility.class, PlayerDataStorage.class, ProfileProvider.class, QuestPackageManager.class,
                PlayerHider.class, RPGMenu.class, Conversations.class, Instructions.class,
                ProcessorDataLoader.class, IntegrationManager.class, BetonQuestApiService.class, FastStatsMetrics.class);
    }

    @Override
    protected void load(final DependencyProvider dependencyProvider) {
        final Plugin plugin = getDependency(Plugin.class);
        final BukkitScheduler scheduler = getDependency(BukkitScheduler.class);
        final ConfigAccessor config = getDependency(ConfigAccessor.class);
        final Instructions instructions = getDependency(Instructions.class);
        final Compatibility compatibility = getDependency(Compatibility.class);
        final PlayerDataStorage dataStorage = getDependency(PlayerDataStorage.class);
        final ProfileProvider profileProvider = getDependency(ProfileProvider.class);
        final PlayerHider playerHider = getDependency(PlayerHider.class);
        final RPGMenu menu = getDependency(RPGMenu.class);
        final Conversations conversations = getDependency(Conversations.class);
        final QuestPackageManager packageManager = getDependency(QuestPackageManager.class);
        final ProcessorDataLoader processorDataLoader = getDependency(ProcessorDataLoader.class);
        final IntegrationManager integrationManager = getDependency(IntegrationManager.class);
        final BetonQuestApiService betonQuestApiService = getDependency(BetonQuestApiService.class);
        final FastStatsMetrics fasts = getDependency(FastStatsMetrics.class);

        scheduler.scheduleSyncDelayedTask(plugin, () -> {
            integrationManager.postEnable(betonQuestApiService);
            compatibility.logAndInitHologramProvider();
            processorDataLoader.loadData(packageManager.getPackages().values());
            menu.syncCommands();
            dataStorage.initProfiles(profileProvider.getOnlineProfiles(), conversations);
            playerHider.load(packageManager, instructions);
            playerHider.start(scheduler, config);
            fasts.reload();
        });
    }
}
