package org.betonquest.betonquest.notify.io;

import org.betonquest.betonquest.api.QuestException;
import org.betonquest.betonquest.api.config.quest.QuestPackage;
import org.betonquest.betonquest.api.service.placeholder.PlaceholderManager;
import org.betonquest.betonquest.kernel.scheduler.SchedulerProvider;
import org.betonquest.betonquest.notify.NotifyIO;
import org.betonquest.betonquest.notify.NotifyIOFactory;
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
     * Scheduler provider to start tasks.
     */
    private final SchedulerProvider schedulerProvider;

    /**
     * Create a new factory.
     *
     * @param placeholderManager the {@link PlaceholderManager} to create and resolve placeholders
     * @param schedulerProvider  the scheduler provider to start tasks
     */
    public AdvancementNotifyIOFactory(final PlaceholderManager placeholderManager,
                                      final SchedulerProvider schedulerProvider) {
        this.placeholders = placeholderManager;
        this.schedulerProvider = schedulerProvider;
    }

    @Override
    public NotifyIO create(@Nullable final QuestPackage pack,
                           final Map<String, String> categoryData) throws QuestException {
        return new AdvancementNotifyIO(placeholders, pack, categoryData, schedulerProvider);
    }
}
