package org.betonquest.betonquest.schedule.impl.gametime;

import org.betonquest.betonquest.api.identifier.ActionIdentifier;
import org.betonquest.betonquest.api.identifier.ScheduleIdentifier;
import org.betonquest.betonquest.api.logger.BetonQuestLogger;
import org.betonquest.betonquest.api.schedule.CatchupStrategy;
import org.betonquest.betonquest.api.service.action.ActionManager;
import org.betonquest.betonquest.api.service.schedule.GameTimeChangeListener;
import org.betonquest.betonquest.api.service.schedule.GameTimeService;
import org.betonquest.betonquest.api.service.schedule.ScheduleManager;
import org.betonquest.betonquest.schedule.impl.gametime.daily.GameTimeDailySchedule;
import org.betonquest.betonquest.schedule.impl.gametime.daily.GameTimeDailyScheduler;
import org.bukkit.World;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicReference;

import static org.mockito.Mockito.*;

/**
 * Tests catch-up and world isolation for game-time schedulers.
 */
class GameTimeSchedulerTest {

    private static final String TIME_SOURCE = "minecraft";

    private static final String TIME_CHANGE_CAUSE = "command";

    private static final String GAME_TIME_STATE_KEY = "game-time-last-run";

    /* default */
    GameTimeSchedulerTest() {
    }

    private AtomicReference<GameTimeChangeListener> captureListener(final GameTimeService gameTimeService) {
        final AtomicReference<GameTimeChangeListener> listener = new AtomicReference<>();
        doAnswer(invocation -> {
            listener.set(invocation.getArgument(0));
            return null;
        }).when(gameTimeService).addTimeChangeListener(any(GameTimeChangeListener.class));
        return listener;
    }

    @Test
    void excludes_configured_time_change_causes_from_catchup() {
        final World world = mock(World.class);
        when(world.getUID()).thenReturn(UUID.randomUUID());
        final ScheduleIdentifier scheduleIdentifier = mock(ScheduleIdentifier.class);
        final List<ActionIdentifier> actions = List.of(mock(ActionIdentifier.class));
        final GameTimeScheduleConfig config = new GameTimeScheduleConfig(world, "minecraft", LocalDate.of(0, 1, 1), Set.of("command"));
        final GameTimeDailySchedule schedule = new GameTimeDailySchedule(scheduleIdentifier, actions, CatchupStrategy.ALL, config, LocalTime.of(8, 0));
        final LocalDateTime start = LocalDateTime.of(0, 1, 1, 0, 0);
        final LocalDateTime skippedTo = LocalDateTime.of(0, 1, 3, 0, 0);
        final GameTimeService gameTimeService = mock(GameTimeService.class);
        when(gameTimeService.getTime(TIME_SOURCE, world)).thenReturn(start);
        final ScheduleManager scheduleManager = mock(ScheduleManager.class);
        when(scheduleManager.getState(scheduleIdentifier, GAME_TIME_STATE_KEY)).thenReturn(Optional.of(start.toString()));
        final ActionManager actionManager = mock(ActionManager.class);
        final AtomicReference<GameTimeChangeListener> listener = captureListener(gameTimeService);
        final GameTimeDailyScheduler scheduler = new GameTimeDailyScheduler(mock(BetonQuestLogger.class), actionManager,
                gameTimeService, scheduleManager);
        scheduler.addSchedule(schedule);
        scheduler.start(start);

        listener.get().onTimeChange(TIME_SOURCE, world, start, skippedTo, TIME_CHANGE_CAUSE);

        verify(actionManager, never()).run(null, actions);
        verify(scheduleManager).setState(scheduleIdentifier, GAME_TIME_STATE_KEY, skippedTo.toString());
    }

    @Test
    void catches_up_all_missed_daily_runs() {
        final World world = mock(World.class);
        when(world.getUID()).thenReturn(UUID.randomUUID());
        final ScheduleIdentifier scheduleIdentifier = mock(ScheduleIdentifier.class);
        final List<ActionIdentifier> actions = List.of(mock(ActionIdentifier.class));
        final GameTimeScheduleConfig config = new GameTimeScheduleConfig(world, "minecraft", LocalDate.of(0, 1, 1), Set.of());
        final GameTimeDailySchedule schedule = new GameTimeDailySchedule(scheduleIdentifier, actions, CatchupStrategy.ALL, config, LocalTime.of(8, 0));
        final LocalDateTime start = LocalDateTime.of(0, 1, 1, 0, 0);
        final LocalDateTime skippedTo = LocalDateTime.of(0, 1, 3, 0, 0);
        final GameTimeService gameTimeService = mock(GameTimeService.class);
        when(gameTimeService.getTime(TIME_SOURCE, world)).thenReturn(start);
        final ScheduleManager scheduleManager = mock(ScheduleManager.class);
        when(scheduleManager.getState(scheduleIdentifier, GAME_TIME_STATE_KEY)).thenReturn(Optional.of(start.toString()));
        final ActionManager actionManager = mock(ActionManager.class);
        final AtomicReference<GameTimeChangeListener> listener = captureListener(gameTimeService);
        final GameTimeDailyScheduler scheduler = new GameTimeDailyScheduler(mock(BetonQuestLogger.class), actionManager,
                gameTimeService, scheduleManager);
        scheduler.addSchedule(schedule);
        scheduler.start(start);
        listener.get().onTimeChange(TIME_SOURCE, world, start, skippedTo, TIME_CHANGE_CAUSE);

        verify(actionManager, times(2)).run(null, actions);
        verify(scheduleManager).setState(scheduleIdentifier, GAME_TIME_STATE_KEY, skippedTo.toString());
    }

    @Test
    void ignores_time_changes_in_other_worlds() {
        final World world = mock(World.class);
        final World otherWorld = mock(World.class);
        when(world.getUID()).thenReturn(UUID.randomUUID());
        when(otherWorld.getUID()).thenReturn(UUID.randomUUID());
        final ScheduleIdentifier scheduleIdentifier = mock(ScheduleIdentifier.class);
        final List<ActionIdentifier> actions = List.of(mock(ActionIdentifier.class));
        final GameTimeScheduleConfig config = new GameTimeScheduleConfig(world, "minecraft", LocalDate.of(0, 1, 1), Set.of());
        final GameTimeDailySchedule schedule = new GameTimeDailySchedule(scheduleIdentifier, actions, CatchupStrategy.ALL, config, LocalTime.of(8, 0));
        final LocalDateTime start = LocalDateTime.of(0, 1, 1, 0, 0);
        final GameTimeService gameTimeService = mock(GameTimeService.class);
        when(gameTimeService.getTime(TIME_SOURCE, world)).thenReturn(start);
        final ScheduleManager scheduleManager = mock(ScheduleManager.class);
        final ActionManager actionManager = mock(ActionManager.class);
        final AtomicReference<GameTimeChangeListener> listener = captureListener(gameTimeService);
        final GameTimeDailyScheduler scheduler = new GameTimeDailyScheduler(mock(BetonQuestLogger.class), actionManager,
                gameTimeService, scheduleManager);
        scheduler.addSchedule(schedule);
        scheduler.start(start);
        listener.get().onTimeChange(TIME_SOURCE, otherWorld, start, start.plusDays(2), TIME_CHANGE_CAUSE);

        verify(actionManager, never()).run(null, actions);
    }
}
