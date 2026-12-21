package org.betonquest.betonquest.api.service.schedule;

import org.bukkit.World;

import java.time.LocalDateTime;

/**
 * Provides world-related schedule time and accepts time sources and change events from plugins.
 *
 * @since 3.4.0
 */
public interface GameTimeService {

    /**
     * Gets the current time from a registered source.
     *
     * @param source the source name
     * @param world  the world for which to get the time
     * @return the current calendar time
     * @since 3.4.0
     */
    LocalDateTime getTime(String source, World world);

    /**
     * Registers a time source that plugins can use for schedules.
     *
     * @param name   the unique source name
     * @param source the source to register
     * @since 3.4.0
     */
    void registerTimeSource(String name, GameTimeSource source);

    /**
     * Registers a listener for changes from any time source.
     *
     * @param listener the listener to register
     * @since 3.4.0
     */
    void addTimeChangeListener(GameTimeChangeListener listener);

    /**
     * Publishes a time change from a source to registered listeners.
     *
     * @param source       the source name
     * @param world        the affected world
     * @param previousTime the time before the change
     * @param currentTime  the time after the change
     * @param cause        the reason for the change
     * @since 3.4.0
     */
    void notifyTimeChange(String source, World world, LocalDateTime previousTime, LocalDateTime currentTime, String cause);
}
