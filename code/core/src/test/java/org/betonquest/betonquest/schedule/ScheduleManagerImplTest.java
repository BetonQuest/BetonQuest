package org.betonquest.betonquest.schedule;

import org.betonquest.betonquest.api.identifier.ScheduleIdentifier;
import org.betonquest.betonquest.api.schedule.Schedule;
import org.betonquest.betonquest.api.schedule.ScheduleRegistry;
import org.betonquest.betonquest.api.service.schedule.GameTimeService;
import org.junit.jupiter.api.Test;

import java.util.Map;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Tests schedule lookup and API access on the core manager.
 */
class ScheduleManagerImplTest {

    /* default */
    ScheduleManagerImplTest() {
    }

    @Test
    void resolves_loaded_schedules_by_identifier() {
        final ScheduleIdentifier scheduleIdentifier = mock(ScheduleIdentifier.class);
        final Schedule schedule = mock(Schedule.class);
        final ActionScheduling scheduling = mock(ActionScheduling.class);
        when(scheduling.getValues()).thenReturn(Map.of(scheduleIdentifier, schedule));
        final ScheduleRegistry registry = mock(ScheduleRegistry.class);
        final GameTimeService gameTimeService = mock(GameTimeService.class);
        final ScheduleManagerImpl manager = new ScheduleManagerImpl(registry, scheduling, gameTimeService);

        assertEquals(Set.of(scheduleIdentifier), manager.getScheduleIds(), "Loaded schedule identifiers should be exposed");
        assertEquals(Optional.of(schedule), manager.getSchedule(scheduleIdentifier), "Loaded schedules should resolve by identifier");
    }

    @Test
    void exposes_registry_and_game_time_service() {
        final ScheduleRegistry registry = mock(ScheduleRegistry.class);
        final GameTimeService gameTimeService = mock(GameTimeService.class);
        final ScheduleManagerImpl manager = new ScheduleManagerImpl(registry, mock(ActionScheduling.class), gameTimeService);

        assertSame(registry, manager.registry(), "The manager should expose its schedule registry");
        assertSame(gameTimeService, manager.gameTime(), "The manager should expose its game-time service");
    }

    @Test
    void returns_empty_for_unknown_schedule() {
        final ScheduleIdentifier scheduleIdentifier = mock(ScheduleIdentifier.class);
        final ActionScheduling scheduling = mock(ActionScheduling.class);
        when(scheduling.getValues()).thenReturn(Map.of());
        final ScheduleManagerImpl manager = new ScheduleManagerImpl(mock(ScheduleRegistry.class), scheduling,
                mock(GameTimeService.class));

        assertEquals(Optional.empty(), manager.getSchedule(scheduleIdentifier), "Unknown schedules should not resolve");
    }
}
