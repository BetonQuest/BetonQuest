package org.betonquest.betonquest.mc_1_20_6.scheduler;

import io.papermc.paper.threadedregions.scheduler.ScheduledTask;
import org.betonquest.betonquest.api.scheduler.PlatformTask;
import org.bukkit.plugin.Plugin;

/**
 * The Folia implementation of {@link PlatformTask}.
 * <p>
 * Essentially an adapter for {@link ScheduledTask}.
 */
public class FoliaTask implements PlatformTask {

    /**
     * The scheduled task to wrap.
     */
    private final ScheduledTask scheduledTask;

    /**
     * Creates a new Folia task.
     *
     * @param scheduledTask the scheduled task to wrap
     */
    public FoliaTask(final ScheduledTask scheduledTask) {
        this.scheduledTask = scheduledTask;
    }

    @Override
    public boolean isCancelled() {
        return scheduledTask.isCancelled();
    }

    @Override
    public boolean isRepeating() {
        return scheduledTask.isRepeatingTask();
    }

    @Override
    public Plugin getPlugin() {
        return scheduledTask.getOwningPlugin();
    }

    @Override
    public void cancel() {
        scheduledTask.cancel();
    }
}
