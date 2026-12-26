package org.betonquest.betonquest.mc_1_20_6.scheduler;

import org.betonquest.betonquest.api.scheduler.PlatformTask;
import org.betonquest.betonquest.api.scheduler.TaskBuilder;
import org.bukkit.plugin.Plugin;

import java.util.Optional;
import java.util.function.Consumer;

/**
 * This class is used to build tasks for the Folia scheduler.
 */
public class FoliaTaskBuilder implements TaskBuilder {

    /**
     * The configuration for the task.
     */
    private final FoliaTaskConfiguration configuration;

    /**
     * The plugin that will be associated with the task.
     */
    private Plugin plugin;

    /**
     * The interval in ticks for repeating tasks.
     * <p>
     * Or negative if the task should not repeat.
     */
    private long interval;

    /**
     * The delay in ticks for the task.
     * <p>
     * Or negative if the task should not run after a delay.
     */
    private long delay;

    /**
     * Creates a new FoliaTaskBuilder with the specified plugin.
     *
     * @param plugin        the plugin that will be associated with the task
     * @param configuration the configuration for the task
     */
    public FoliaTaskBuilder(final Plugin plugin, final FoliaTaskConfiguration configuration) {
        this.plugin = plugin;
        this.configuration = configuration;
    }

    @Override
    public TaskBuilder repeat(final long intervalTicks) {
        this.interval = intervalTicks;
        return this;
    }

    @Override
    public TaskBuilder delay(final long delayTicks) {
        this.delay = delayTicks;
        return this;
    }

    @Override
    public TaskBuilder withPlugin(final Plugin plugin) {
        this.plugin = plugin;
        return this;
    }

    @Override
    public Optional<PlatformTask> run(final Runnable runnable) {
        return run(task -> runnable.run());
    }

    @Override
    public Optional<PlatformTask> run(final Consumer<PlatformTask> taskConsumer) {
        return configuration.run(plugin, taskConsumer, delay, interval);
    }
}
