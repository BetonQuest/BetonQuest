package org.betonquest.betonquest.schedule;

import org.betonquest.betonquest.api.identifier.ScheduleIdentifier;
import org.betonquest.betonquest.api.schedule.Schedule;
import org.betonquest.betonquest.api.schedule.ScheduleRegistry;
import org.betonquest.betonquest.api.service.schedule.GameTimeService;
import org.betonquest.betonquest.api.service.schedule.ScheduleManager;

import java.time.Instant;
import java.util.Collection;
import java.util.Optional;
import java.util.Set;

/**
 * Core implementation of the public schedule manager.
 */
public class ScheduleManagerImpl implements ScheduleManager {

    /**
     * Package-cache section containing all schedule state.
     */
    private static final String CACHE_KEY = "schedules";

    /**
     * Registry of built-in and plugin-provided schedule types.
     */
    private final ScheduleRegistry scheduleTypeRegistry;

    /**
     * Processor that owns the currently loaded schedules.
     */
    private final ActionScheduling scheduling;

    /**
     * Service that supplies world and plugin time.
     */
    private final GameTimeService gameTimeService;

    /**
     * Creates a manager backed by the package cache and the active schedule processor.
     *
     * @param registry        registry of available schedule types
     * @param scheduling      processor for loaded schedules
     * @param gameTimeService service for world and plugin time
     */
    public ScheduleManagerImpl(final ScheduleRegistry registry, final ActionScheduling scheduling,
                               final GameTimeService gameTimeService) {
        this.scheduleTypeRegistry = registry;
        this.scheduling = scheduling;
        this.gameTimeService = gameTimeService;
    }

    @Override
    public ScheduleRegistry registry() {
        return scheduleTypeRegistry;
    }

    @Override
    public Set<ScheduleIdentifier> getScheduleIds() {
        return Set.copyOf(scheduling.getValues().keySet());
    }

    @Override
    public Optional<Schedule> getSchedule(final ScheduleIdentifier schedule) {
        return Optional.ofNullable(scheduling.getValues().get(schedule));
    }

    @Override
    public Optional<String> getState(final ScheduleIdentifier schedule, final String key) {
        return schedule.getPackage().getCache().read(CACHE_KEY)
                .map(section -> section.getString(statePath(schedule, key)))
                .flatMap(Optional::ofNullable);
    }

    @Override
    public void setState(final ScheduleIdentifier schedule, final String key, final String value) {
        schedule.getPackage().getCache().write(CACHE_KEY, section -> section.set(statePath(schedule, key), value));
    }

    @Override
    public void removeState(final ScheduleIdentifier schedule, final String key) {
        schedule.getPackage().getCache().write(CACHE_KEY, section -> section.set(statePath(schedule, key), null));
    }

    @Override
    public Optional<String> getRawLastExecutionTime(final ScheduleIdentifier schedule) {
        return schedule.getPackage().getCache().read(CACHE_KEY).map(section -> section.getString(schedule.get()))
                .flatMap(Optional::ofNullable);
    }

    @Override
    public void cacheRawExecutionTime(final ScheduleIdentifier schedule, final String rawTime) {
        schedule.getPackage().getCache().write(CACHE_KEY, section -> section.set(schedule.get(), rawTime));
    }

    @Override
    public Optional<Instant> getLastExecutionTime(final ScheduleIdentifier schedule) {
        return getRawLastExecutionTime(schedule).map(Instant::parse);
    }

    @Override
    public void cacheExecutionTime(final Instant now, final ScheduleIdentifier schedule) {
        cacheRawExecutionTime(schedule, now.toString());
    }

    @Override
    public boolean isCached(final ScheduleIdentifier schedule) {
        return getRawLastExecutionTime(schedule).isPresent();
    }

    @Override
    public void cacheStartupTime(final Instant now, final Collection<ScheduleIdentifier> schedules) {
        for (final ScheduleIdentifier schedule : schedules) {
            if (!isCached(schedule)) {
                cacheExecutionTime(now, schedule);
            }
        }
    }

    @Override
    public GameTimeService gameTime() {
        return gameTimeService;
    }

    private String statePath(final ScheduleIdentifier schedule, final String key) {
        return schedule.get() + ".state." + key;
    }
}
