package org.betonquest.betonquest.api.service.schedule;

import org.bukkit.World;

import java.time.LocalDateTime;

/**
 * Supplies a calendar time for a world to the schedule manager.
 *
 * @since 3.4.0
 */
@FunctionalInterface
public interface GameTimeSource {

    /**
     * Gets the current time for a world.
     *
     * @param world the world for which to provide time
     * @return the current calendar time
     * @since 3.4.0
     */
    LocalDateTime getTime(World world);
}