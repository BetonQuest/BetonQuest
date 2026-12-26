package org.betonquest.betonquest.lib.scheduler;

import org.betonquest.betonquest.api.scheduler.PlatformTask;
import org.betonquest.betonquest.api.scheduler.TaskBuilder;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitTask;

import java.util.Optional;
import java.util.function.Consumer;

/**
 * Default implementation of the {@link TaskBuilder} interface.
 */
public class DefaultTaskBuilder implements TaskBuilder {

    /**
     * Whether the task should be executed asynchronously.
     */
    private final boolean async;

    /**
     * The plugin that will be associated with the task.
     */
    private Plugin plugin;

    /**
     * The delay in ticks before the task is executed.
     */
    private long delayTicks;

    /**
     * The interval in ticks between task executions.
     */
    private long intervalTicks;

    /**
     * Constructs a new DefaultTaskBuilder with the specified plugin and asynchronous execution flag.
     *
     * @param plugin the plugin that will be associated with the task
     * @param async  whether the task should be executed asynchronously
     */
    public DefaultTaskBuilder(final Plugin plugin, final boolean async) {
        this.plugin = plugin;
        this.async = async;
        this.delayTicks = 0;
        this.intervalTicks = 0;
    }

    @Override
    public TaskBuilder repeat(final long intervalTicks) {
        this.intervalTicks = intervalTicks;
        return this;
    }

    @Override
    public TaskBuilder delay(final long delayTicks) {
        this.delayTicks = delayTicks;
        return this;
    }

    @Override
    public TaskBuilder withPlugin(final Plugin plugin) {
        this.plugin = plugin;
        return this;
    }

    @Override
    public Optional<PlatformTask> run(final Runnable runnable) {
        if (async) {
            return runAsync(runnable);
        }
        return runSync(runnable);
    }

    @Override
    public Optional<PlatformTask> run(final Consumer<PlatformTask> taskConsumer) {
        if (async) {
            return runAsync(taskConsumer);
        }
        return runSync(taskConsumer);
    }

    private Optional<PlatformTask> runSync(final Runnable runnable) {
        if (intervalTicks > 0) {
            final BukkitTask result = plugin.getServer().getScheduler().runTaskTimer(plugin, runnable, delayTicks, intervalTicks);
            return Optional.of(new DefaultPlatformTask(result, true));
        }
        if (delayTicks > 0) {
            final BukkitTask result = plugin.getServer().getScheduler().runTaskLater(plugin, runnable, delayTicks);
            return Optional.of(new DefaultPlatformTask(result, false));
        }
        final BukkitTask result = plugin.getServer().getScheduler().runTask(plugin, runnable);
        return Optional.of(new DefaultPlatformTask(result, false));
    }

    private Optional<PlatformTask> runSync(final Consumer<PlatformTask> taskConsumer) {
        if (intervalTicks > 0) {
            plugin.getServer().getScheduler().runTaskTimer(plugin, bukkitTask -> taskConsumer.accept(new DefaultPlatformTask(bukkitTask, true)), delayTicks, intervalTicks);
            return Optional.empty();
        }
        if (delayTicks > 0) {
            plugin.getServer().getScheduler().runTaskLater(plugin, bukkitTask -> taskConsumer.accept(new DefaultPlatformTask(bukkitTask, false)), delayTicks);
            return Optional.empty();
        }
        plugin.getServer().getScheduler().runTask(plugin, bukkitTask -> taskConsumer.accept(new DefaultPlatformTask(bukkitTask, false)));
        return Optional.empty();
    }

    private Optional<PlatformTask> runAsync(final Runnable runnable) {
        if (intervalTicks > 0) {
            final BukkitTask result = plugin.getServer().getScheduler().runTaskTimerAsynchronously(plugin, runnable, delayTicks, intervalTicks);
            return Optional.of(new DefaultPlatformTask(result, true));
        }
        if (delayTicks > 0) {
            final BukkitTask result = plugin.getServer().getScheduler().runTaskLaterAsynchronously(plugin, runnable, delayTicks);
            return Optional.of(new DefaultPlatformTask(result, false));
        }
        final BukkitTask result = plugin.getServer().getScheduler().runTaskAsynchronously(plugin, runnable);
        return Optional.of(new DefaultPlatformTask(result, false));
    }

    private Optional<PlatformTask> runAsync(final Consumer<PlatformTask> taskConsumer) {
        if (intervalTicks > 0) {
            plugin.getServer().getScheduler().runTaskTimerAsynchronously(plugin, bukkitTask -> taskConsumer.accept(new DefaultPlatformTask(bukkitTask, true)), delayTicks, intervalTicks);
            return Optional.empty();
        }
        if (delayTicks > 0) {
            plugin.getServer().getScheduler().runTaskLaterAsynchronously(plugin, bukkitTask -> taskConsumer.accept(new DefaultPlatformTask(bukkitTask, false)), delayTicks);
            return Optional.empty();
        }
        plugin.getServer().getScheduler().runTaskAsynchronously(plugin, bukkitTask -> taskConsumer.accept(new DefaultPlatformTask(bukkitTask, false)));
        return Optional.empty();
    }
}
