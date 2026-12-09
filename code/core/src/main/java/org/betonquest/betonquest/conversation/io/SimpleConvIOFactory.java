package org.betonquest.betonquest.conversation.io;

import org.betonquest.betonquest.api.config.ConfigAccessor;
import org.betonquest.betonquest.api.config.Localizations;
import org.betonquest.betonquest.api.logger.BetonQuestLoggerFactory;
import org.betonquest.betonquest.api.profile.OnlineProfile;
import org.betonquest.betonquest.conversation.Conversation;
import org.betonquest.betonquest.conversation.ConversationColors;
import org.betonquest.betonquest.conversation.ConversationIO;
import org.betonquest.betonquest.conversation.ConversationIOFactory;
import org.betonquest.betonquest.kernel.scheduler.SchedulerProvider;
import org.bukkit.plugin.Plugin;

/**
 * Simple chat-based conversation output.
 */
public class SimpleConvIOFactory implements ConversationIOFactory {

    /**
     * The logger factory to create new logger instances.
     */
    private final BetonQuestLoggerFactory loggerFactory;

    /**
     * The plugin configuration accessor.
     */
    private final ConfigAccessor config;

    /**
     * The plugin instance.
     */
    private final Plugin plugin;

    /**
     * The scheduler provider to pass to the conversation IO.
     */
    private final SchedulerProvider schedulerProvider;

    /**
     * The Localizations instance.
     */
    private final Localizations localizations;

    /**
     * The colors used for the conversation.
     */
    private final ConversationColors colors;

    /**
     * Create a new Simple conversation IO factory.
     *
     * @param loggerFactory the logger factory to create new logger instances
     * @param config        the plugin configuration accessor
     * @param plugin            the plugin instance
     * @param schedulerProvider the scheduler provider to pass to the conversation IO
     * @param localizations     the Localizations instance
     * @param colors        the colors used for the conversation
     */
    public SimpleConvIOFactory(final BetonQuestLoggerFactory loggerFactory, final ConfigAccessor config, final Plugin plugin,
                               final SchedulerProvider schedulerProvider, final Localizations localizations,
                               final ConversationColors colors) {
        this.loggerFactory = loggerFactory;
        this.config = config;
        this.plugin = plugin;
        this.schedulerProvider = schedulerProvider;
        this.localizations = localizations;
        this.colors = colors;
    }

    @Override
    public ConversationIO parse(final Conversation conversation, final OnlineProfile onlineProfile) {
        return new SimpleConvIO(loggerFactory.create(SimpleConvIO.class), config, plugin, schedulerProvider,
                localizations, conversation, onlineProfile, colors);
    }
}
