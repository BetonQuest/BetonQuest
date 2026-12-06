package org.betonquest.betonquest.api.schedule;

import org.betonquest.betonquest.api.quest.FeatureRegistry;

import java.util.Collection;
import java.util.Set;

/**
 * Registers and resolves schedule types by their names.
 *
 * @since 3.4.0
 */
public interface ScheduleRegistry extends FeatureRegistry<ScheduleType<?, ?>> {

    /**
     * Registers a schedule factory and scheduler under a type name.
     *
     * @param name            the type name
     * @param scheduleFactory the factory that creates schedules
     * @param scheduler       the scheduler that runs the schedules
     * @param <S>             the schedule type
     * @since 3.4.0
     */
    <S extends Schedule> void register(String name, ScheduleFactory<S> scheduleFactory, Scheduler<S, ?> scheduler);

    /**
     * Gets all registered schedule types.
     *
     * @return the registered schedule types
     * @since 3.4.0
     */
    Collection<ScheduleType<?, ?>> getRegisteredTypes();

    /**
     * Gets the names of registered schedule types.
     *
     * @return an immutable set of registered names
     * @since 3.4.0
     */
    Set<String> getRegisteredTypeNames();
}
