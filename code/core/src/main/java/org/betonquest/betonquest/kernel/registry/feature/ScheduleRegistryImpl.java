package org.betonquest.betonquest.kernel.registry.feature;

import org.betonquest.betonquest.api.logger.BetonQuestLogger;
import org.betonquest.betonquest.api.schedule.Schedule;
import org.betonquest.betonquest.api.schedule.ScheduleFactory;
import org.betonquest.betonquest.api.schedule.ScheduleType;
import org.betonquest.betonquest.api.schedule.Scheduler;
import org.betonquest.betonquest.kernel.registry.FactoryRegistry;

import java.util.Collection;
import java.util.Set;

/**
 * Registry for usable schedule type in the Action scheduler.
 */
public class ScheduleRegistryImpl extends FactoryRegistry<ScheduleType<?, ?>> implements org.betonquest.betonquest.api.schedule.ScheduleRegistry {

    /**
     * Create a new type registry.
     *
     * @param log the logger that will be used for logging
     */
    public ScheduleRegistryImpl(final BetonQuestLogger log) {
        super(log, "Scheduler");
    }

    /**
     * Register a new schedule type.
     *
     * @param name            name of the schedule type
     * @param scheduleFactory factory that creates schedules
     * @param scheduler       instance of the scheduler
     * @param <S>             type of schedule
     */
    @Override
    public <S extends Schedule> void register(final String name, final ScheduleFactory<S> scheduleFactory, final Scheduler<S, ?> scheduler) {
        register(name, new RegisteredScheduleType<>(scheduleFactory, scheduler));
    }

    /**
     * Get all registered Schedule types.
     *
     * @return an unmodifiable copy
     */
    @Override
    public Collection<ScheduleType<?, ?>> getRegisteredTypes() {
        return Set.copyOf(types.values());
    }

    /**
     * Gets the names of registered schedule types.
     *
     * @return the registered type names
     */
    @Override
    public Set<String> getRegisteredTypeNames() {
        return Set.copyOf(keySet());
    }

    private record RegisteredScheduleType<S extends Schedule, T>(ScheduleFactory<S> scheduleFactory,
                                                                 Scheduler<S, T> scheduler) implements ScheduleType<S, T> {

    }
}
