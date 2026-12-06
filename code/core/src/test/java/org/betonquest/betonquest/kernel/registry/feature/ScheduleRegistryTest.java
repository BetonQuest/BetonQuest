package org.betonquest.betonquest.kernel.registry.feature;

import org.betonquest.betonquest.api.logger.BetonQuestLogger;
import org.betonquest.betonquest.api.schedule.Schedule;
import org.betonquest.betonquest.api.schedule.ScheduleFactory;
import org.betonquest.betonquest.api.schedule.ScheduleType;
import org.betonquest.betonquest.api.schedule.Scheduler;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Tests registration and lookup through the public schedule registry.
 */
class ScheduleRegistryTest {

    /* default */
    ScheduleRegistryTest() {
    }

    @Test
    void register_and_resolve_custom_type() throws Exception {
        final ScheduleRegistryImpl registry = new ScheduleRegistryImpl(mock(BetonQuestLogger.class));
        final ScheduleFactory<Schedule> factory = mock(ScheduleFactory.class);
        final Scheduler<Schedule, Long> scheduler = mock(Scheduler.class);

        registry.register("custom", factory, scheduler);

        final ScheduleType<?, ?> registeredType = registry.getFactory("custom");
        assertSame(factory, registeredType.scheduleFactory(), "The registered type should retain its factory");
        assertSame(scheduler, registeredType.scheduler(), "The registered type should retain its scheduler");
    }

    @Test
    void exposes_registered_types_and_names() throws Exception {
        final ScheduleRegistryImpl registry = new ScheduleRegistryImpl(mock(BetonQuestLogger.class));
        final ScheduleFactory<Schedule> factory = mock(ScheduleFactory.class);
        final Scheduler<Schedule, Long> scheduler = mock(Scheduler.class);
        registry.register("custom", factory, scheduler);
        final ScheduleType<?, ?> registeredType = registry.getFactory("custom");

        assertEquals(Set.of("custom"), registry.getRegisteredTypeNames(), "Registered type names should be exposed");
        assertEquals(Set.of(registeredType), Set.copyOf(registry.getRegisteredTypes()), "Registered types should be exposed");
    }
}
