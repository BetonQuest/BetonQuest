package org.betonquest.betonquest.api.scheduler;

import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.Entity;

/**
 * Interface for scheduling tasks on the platform.
 *
 * @since 3.4.0
 */
public interface PlatformScheduler {

    /**
     * Gets a builder for scheduling tasks globally.
     *
     * @return a builder for scheduling tasks globally
     * @since 3.4.0
     */
    TaskBuilder global();

    /**
     * Gets a builder for scheduling asynchronous tasks.
     *
     * @return a builder for scheduling asynchronous tasks
     * @since 3.4.0
     */
    TaskBuilder async();

    /**
     * Gets a builder for scheduling tasks for a specific entity.
     *
     * @param entity the entity for which to schedule tasks
     * @return a builder for scheduling tasks for the specified entity
     * @since 3.4.0
     */
    TaskBuilder forEntity(Entity entity);

    /**
     * Gets a builder for scheduling tasks for a specific entity.
     *
     * @param entity  the entity for which to schedule tasks
     * @param retired the task to run when the entity is invalidated before the task is done executing
     * @return a builder for scheduling tasks for the specified entity
     * @since 3.4.0
     */
    TaskBuilder forEntity(Entity entity, Runnable retired);

    /**
     * Gets a builder for scheduling tasks for a specific chunk.
     *
     * @param world  the world for which to schedule tasks
     * @param chunkX the X coordinate of the chunk for which to schedule tasks
     * @param chunkY the Y coordinate of the chunk for which to schedule tasks
     * @return a builder for scheduling tasks for the specified world
     * @since 3.4.0
     */
    TaskBuilder forChunk(World world, int chunkX, final int chunkY);

    /**
     * Gets a builder for scheduling tasks for a specific location.
     *
     * @param location the location for which to schedule tasks
     * @return a builder for scheduling tasks for the specified location
     * @since 3.4.0
     */
    TaskBuilder forLocation(Location location);
}
