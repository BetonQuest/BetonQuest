package org.betonquest.betonquest.lib.scheduler;

import org.betonquest.betonquest.api.scheduler.PlatformTask;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitTask;

/**
 * Default implementation of the {@link PlatformTask} interface.
 */
public class DefaultPlatformTask implements PlatformTask {

    /**
     * The Bukkit task that this platform task is based on.
     */
    private final BukkitTask bukkitTask;

    /**
     * Whether this task is repeating or not.
     */
    private final boolean repeating;

    /**
     * Creates a new instance of the {@link DefaultPlatformTask} class.
     *
     * @param bukkitTask the Bukkit task that this platform task is based on
     * @param repeating  whether this task is repeating or not
     */
    public DefaultPlatformTask(final BukkitTask bukkitTask, final boolean repeating) {
        this.bukkitTask = bukkitTask;
        this.repeating = repeating;
    }

    @Override
    public boolean isCancelled() {
        return bukkitTask.isCancelled();
    }

    @Override
    public boolean isRepeating() {
        return repeating;
    }

    @Override
    public Plugin getPlugin() {
        return bukkitTask.getOwner();
    }

    @Override
    public void cancel() {
        bukkitTask.cancel();
    }
}
