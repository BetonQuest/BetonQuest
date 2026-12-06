package org.betonquest.betonquest.api.service.schedule;

import org.bukkit.World;

import java.time.LocalDateTime;

/**
 * Receives notifications when a registered game-time source changes time.
 *
 * @since 3.4.0
 */
@FunctionalInterface
public interface GameTimeChangeListener {

    /**
     * Handles a time change.
     *
     * @param source       the name of the time source
     * @param world        the affected world
     * @param previousTime the time before the change
     * @param currentTime  the time after the change
     * @param cause        the reason for the change
     * @since 3.4.0
     */
    void onTimeChange(String source, World world, LocalDateTime previousTime, LocalDateTime currentTime, String cause);
}
