package org.betonquest.betonquest.api.service.schedule;

import org.betonquest.betonquest.api.identifier.ScheduleIdentifier;
import org.betonquest.betonquest.api.schedule.Schedule;
import org.betonquest.betonquest.api.schedule.ScheduleRegistry;
import org.jetbrains.annotations.Contract;

import java.time.Instant;
import java.util.Collection;
import java.util.Optional;
import java.util.Set;

/**
 * Manages loaded schedules, registered schedule types, persistent schedule state, and game time.
 *
 * @since 3.4.0
 */
public interface ScheduleManager {

    /**
     * Gets the registry used to register and resolve schedule types.
     *
     * @return the schedule registry
     * @since 3.4.0
     */
    @Contract(pure = true)
    ScheduleRegistry registry();

    /**
     * Gets the identifiers of currently loaded schedules.
     *
     * @return the loaded schedule identifiers
     * @since 3.4.0
     */
    @Contract(pure = true)
    Set<ScheduleIdentifier> getScheduleIds();

    /**
     * Gets a loaded schedule by its identifier.
     *
     * @param schedule the schedule identifier
     * @return the schedule, if it is loaded
     * @since 3.4.0
     */
    @Contract(pure = true)
    Optional<Schedule> getSchedule(ScheduleIdentifier schedule);

    /**
     * Reads a persistent string value associated with a schedule.
     *
     * @param schedule the schedule identifier
     * @param key      the key within the schedule state
     * @return the stored value, if present
     * @since 3.4.0
     */
    @Contract(pure = true)
    Optional<String> getState(ScheduleIdentifier schedule, String key);

    /**
     * Stores a persistent string value associated with a schedule.
     *
     * @param schedule the schedule identifier
     * @param key      the key within the schedule state
     * @param value    the value to store
     * @since 3.4.0
     */
    void setState(ScheduleIdentifier schedule, String key, String value);

    /**
     * Removes a persistent value associated with a schedule.
     *
     * @param schedule the schedule identifier
     * @param key      the key within the schedule state
     * @since 3.4.0
     */
    void removeState(ScheduleIdentifier schedule, String key);

    /**
     * Gets the stored last execution time of a schedule as a raw string.
     *
     * @param schedule the schedule identifier
     * @return the stored timestamp, if present
     * @since 3.4.0
     */
    @Contract(pure = true)
    Optional<String> getRawLastExecutionTime(ScheduleIdentifier schedule);

    /**
     * Stores a raw last execution time for a schedule.
     *
     * @param schedule the schedule identifier
     * @param rawTime  the timestamp to store
     * @since 3.4.0
     */
    void cacheRawExecutionTime(ScheduleIdentifier schedule, String rawTime);

    /**
     * Gets the stored last execution time of a schedule.
     *
     * @param schedule the schedule identifier
     * @return the stored timestamp, if present
     * @since 3.4.0
     */
    @Contract(pure = true)
    Optional<Instant> getLastExecutionTime(ScheduleIdentifier schedule);

    /**
     * Stores the last execution time of a schedule.
     *
     * @param now      the execution time
     * @param schedule the schedule identifier
     * @since 3.4.0
     */
    void cacheExecutionTime(Instant now, ScheduleIdentifier schedule);

    /**
     * Checks whether a schedule has a stored execution time.
     *
     * @param schedule the schedule identifier
     * @return whether the schedule has a stored execution time
     * @since 3.4.0
     */
    @Contract(pure = true)
    boolean isCached(ScheduleIdentifier schedule);

    /**
     * Stores the current time for schedules without a previous execution time.
     *
     * @param now       the current time
     * @param schedules the schedule identifiers to initialize
     * @since 3.4.0
     */
    void cacheStartupTime(Instant now, Collection<ScheduleIdentifier> schedules);

    /**
     * Gets the service for world-related and plugin-provided game time.
     *
     * @return the game-time service
     * @since 3.4.0
     */
    @Contract(pure = true)
    GameTimeService gameTime();
}
