package org.betonquest.betonquest.api.scheduler;

import org.bukkit.plugin.Plugin;
import org.jetbrains.annotations.Contract;

import java.util.Optional;
import java.util.function.Consumer;

/**
 * Builder for creating schedules.
 * <p>
 * As this builder is stateless, its configuration can be reused to create multiple tasks.
 *
 * @since 3.4.0
 */
public interface TaskBuilder {

    /**
     * Sets the interval at which the task should be repeated.
     *
     * @param intervalTicks the interval in ticks
     * @return the schedule builder
     * @since 3.4.0
     */
    @Contract("_ -> this")
    TaskBuilder repeat(long intervalTicks);

    /**
     * Sets the delay before the task should be executed.
     *
     * @param delayTicks the delay in ticks
     * @return the schedule builder
     * @since 3.4.0
     */
    @Contract("_ -> this")
    TaskBuilder delay(long delayTicks);

    /**
     * Sets the plugin with which the task should be associated.
     * <p>
     * If the plugin is not set, the task will be associated with the plugin the api was associated with.
     *
     * @param plugin the plugin
     * @return the schedule builder
     * @since 3.4.0
     */
    @Contract("!null -> this")
    TaskBuilder withPlugin(Plugin plugin);

    /**
     * Starts the task.
     * <p>
     * May only return an empty optional if the task could not be started for a non-existing entity.
     *
     * @param runnable the runnable to run as task
     * @return the platform task
     * @since 3.4.0
     */
    Optional<PlatformTask> run(Runnable runnable);

    /**
     * Starts the task.
     * <p>
     * May only return an empty optional if the task could not be started for a non-existing entity.
     *
     * @param taskConsumer the consumer to run as task provided with its own {@link PlatformTask}
     * @return the platform task
     * @since 3.4.0
     */
    Optional<PlatformTask> run(Consumer<PlatformTask> taskConsumer);
}
