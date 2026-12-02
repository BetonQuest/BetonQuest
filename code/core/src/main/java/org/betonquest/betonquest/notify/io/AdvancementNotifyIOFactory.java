package org.betonquest.betonquest.notify.io;

import org.betonquest.betonquest.api.QuestException;
import org.betonquest.betonquest.api.config.quest.QuestPackage;
import org.betonquest.betonquest.api.service.placeholder.PlaceholderManager;
import org.betonquest.betonquest.notify.NotifyIO;
import org.betonquest.betonquest.notify.NotifyIOFactory;
import org.bukkit.plugin.Plugin;
import org.jetbrains.annotations.Nullable;

import java.util.Map;

/**
 * Factory to create {@link AdvancementNotifyIO}s.
 */
public class AdvancementNotifyIOFactory implements NotifyIOFactory {

    /**
     * The {@link PlaceholderManager} to create and resolve placeholders.
     */
    private final PlaceholderManager placeholders;

    /**
     * Plugin to start tasks.
     */
    private final Plugin plugin;

    /**
     * Create a new factory.
     *
     * @param placeholderManager the {@link PlaceholderManager} to create and resolve placeholders
     * @param plugin             the plugin to start tasks
     */
    public AdvancementNotifyIOFactory(final PlaceholderManager placeholderManager, final Plugin plugin) {
        this.placeholders = placeholderManager;
        this.plugin = plugin;
    }

    @Override
    public NotifyIO create(@Nullable final QuestPackage pack, final Map<String, String> categoryData) throws QuestException {
        return new AdvancementNotifyIO(placeholders, pack, categoryData, plugin);
    }
}
