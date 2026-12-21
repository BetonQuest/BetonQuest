package org.betonquest.betonquest.schedule.impl.interval;

import org.betonquest.betonquest.api.identifier.ActionIdentifier;
import org.betonquest.betonquest.api.identifier.ScheduleIdentifier;
import org.betonquest.betonquest.api.logger.BetonQuestLogger;
import org.betonquest.betonquest.api.schedule.CatchupStrategy;
import org.betonquest.betonquest.api.service.action.ActionManager;
import org.betonquest.betonquest.api.service.schedule.GameTimeChangeListener;
import org.betonquest.betonquest.api.service.schedule.GameTimeService;
import org.betonquest.betonquest.schedule.impl.gametime.GameTimeScheduleConfig;
import org.bukkit.World;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

import static org.mockito.Mockito.*;

/**
 * Tests activation, timing, and cleanup of interval schedules.
 */
@SuppressWarnings("PMD.DoNotUseThreads")
class IntervalSchedulerTest {

    private static final String TIME_SOURCE = "minecraft";

    private static final String TIME_CHANGE_CAUSE = "command";

    private static final String TICK_CAUSE = "tick";

    /* default */
    IntervalSchedulerTest() {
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
    void ignores_catchup_and_runs_once_for_game_time_interval_jump() {
        final World world = mock(World.class);
        when(world.getUID()).thenReturn(UUID.randomUUID());
        final ScheduleIdentifier scheduleIdentifier = mock(ScheduleIdentifier.class);
        final List<ActionIdentifier> actions = List.of(mock(ActionIdentifier.class));
        final GameTimeScheduleConfig config = new GameTimeScheduleConfig(world, TIME_SOURCE, LocalDate.of(0, 1, 1), Set.of());
        final IntervalSchedule schedule = new IntervalSchedule(scheduleIdentifier, actions, CatchupStrategy.NONE,
                Duration.ofHours(1), false, config);
        final LocalDateTime start = LocalDateTime.of(0, 1, 1, 0, 0);
        final GameTimeService gameTimeService = mock(GameTimeService.class);
        when(gameTimeService.getTime(TIME_SOURCE, world)).thenReturn(start);
        final ActionManager actionManager = mock(ActionManager.class);
        final AtomicReference<GameTimeChangeListener> listener = captureListener(gameTimeService);
        final IntervalScheduler scheduler = new IntervalScheduler(mock(BetonQuestLogger.class), actionManager, gameTimeService);
        scheduler.addSchedule(schedule);
        scheduler.start(0L);

        listener.get().onTimeChange(TIME_SOURCE, world, start, start.plusHours(5), TIME_CHANGE_CAUSE);

        verify(actionManager, times(1)).run(null, actions);
    }

    @Test
    void starts_game_time_interval_immediately_when_configured() {
        final World world = mock(World.class);
        final ScheduleIdentifier scheduleIdentifier = mock(ScheduleIdentifier.class);
        final List<ActionIdentifier> actions = List.of(mock(ActionIdentifier.class));
        final GameTimeScheduleConfig config = new GameTimeScheduleConfig(world, TIME_SOURCE, LocalDate.of(0, 1, 1), Set.of());
        final IntervalSchedule schedule = new IntervalSchedule(scheduleIdentifier, actions, CatchupStrategy.ALL,
                Duration.ofMinutes(1), true, config);
        final GameTimeService gameTimeService = mock(GameTimeService.class);
        when(gameTimeService.getTime(TIME_SOURCE, world)).thenReturn(LocalDateTime.of(0, 1, 1, 0, 0));
        final ActionManager actionManager = mock(ActionManager.class);
        final IntervalScheduler scheduler = new IntervalScheduler(mock(BetonQuestLogger.class), actionManager, gameTimeService);
        scheduler.addSchedule(schedule);

        scheduler.start(0L);

        verify(actionManager).run(null, actions);
    }

    @Test
    void starts_realtime_interval_from_activation_and_ignores_catchup() {
        final ScheduleIdentifier scheduleIdentifier = mock(ScheduleIdentifier.class);
        final List<ActionIdentifier> actions = List.of(mock(ActionIdentifier.class));
        final IntervalSchedule schedule = new IntervalSchedule(scheduleIdentifier, actions, CatchupStrategy.ALL,
                Duration.ofMillis(250), false, null);
        final GameTimeService gameTimeService = mock(GameTimeService.class);
        final ScheduledExecutorService executor = mock(ScheduledExecutorService.class);
        doReturn(mock(ScheduledFuture.class)).when(executor)
                .scheduleAtFixedRate(any(Runnable.class), eq(250L), eq(250L), eq(TimeUnit.MILLISECONDS));
        final IntervalScheduler scheduler = new IntervalScheduler(mock(BetonQuestLogger.class), mock(ActionManager.class),
                gameTimeService, () -> executor);
        scheduler.addSchedule(schedule);

        scheduler.start(0L);

        verify(executor).scheduleAtFixedRate(any(Runnable.class), eq(250L), eq(250L), eq(TimeUnit.MILLISECONDS));
    }

    @Test
    void stops_realtime_interval_tasks_on_deactivation() {
        final ScheduledExecutorService executor = mock(ScheduledExecutorService.class);
        final ScheduledFuture<?> future = mock(ScheduledFuture.class);
        doReturn(future).when(executor)
                .scheduleAtFixedRate(any(Runnable.class), eq(250L), eq(250L), eq(TimeUnit.MILLISECONDS));
        final IntervalScheduler scheduler = new IntervalScheduler(mock(BetonQuestLogger.class), mock(ActionManager.class),
                mock(GameTimeService.class), () -> executor);
        scheduler.addSchedule(new IntervalSchedule(mock(ScheduleIdentifier.class), List.of(mock(ActionIdentifier.class)),
                CatchupStrategy.NONE, Duration.ofMillis(250), false, null));
        scheduler.start(0L);

        scheduler.stop();
        verify(future).cancel(false);
        verify(executor).shutdownNow();
    }

    @Test
    void starts_realtime_interval_immediately_when_configured() {
        final IntervalSchedule schedule = new IntervalSchedule(mock(ScheduleIdentifier.class),
                List.of(mock(ActionIdentifier.class)), CatchupStrategy.NONE, Duration.ofMillis(50), true, null);
        final ScheduledExecutorService executor = mock(ScheduledExecutorService.class);
        doReturn(mock(ScheduledFuture.class)).when(executor)
                .scheduleAtFixedRate(any(Runnable.class), eq(0L), eq(50L), eq(TimeUnit.MILLISECONDS));
        final IntervalScheduler scheduler = new IntervalScheduler(mock(BetonQuestLogger.class), mock(ActionManager.class),
                mock(GameTimeService.class), () -> executor);
        scheduler.addSchedule(schedule);

        scheduler.start(0L);

        verify(executor).scheduleAtFixedRate(any(Runnable.class), eq(0L), eq(50L), eq(TimeUnit.MILLISECONDS));
        scheduler.stop();
    }

    @Test
    void skips_game_time_interval_causes_and_reanchors_after_activation() {
        final World world = mock(World.class);
        when(world.getUID()).thenReturn(UUID.randomUUID());
        final ScheduleIdentifier scheduleIdentifier = mock(ScheduleIdentifier.class);
        final List<ActionIdentifier> actions = List.of(mock(ActionIdentifier.class));
        final GameTimeScheduleConfig config = new GameTimeScheduleConfig(world, TIME_SOURCE, LocalDate.of(0, 1, 1), Set.of(TIME_CHANGE_CAUSE));
        final IntervalSchedule schedule = new IntervalSchedule(scheduleIdentifier, actions, CatchupStrategy.NONE,
                Duration.ofHours(1), false, config);
        final LocalDateTime start = LocalDateTime.of(0, 1, 1, 0, 0);
        final LocalDateTime restarted = start.plusDays(1);
        final GameTimeService gameTimeService = mock(GameTimeService.class);
        when(gameTimeService.getTime(TIME_SOURCE, world)).thenReturn(start, restarted);
        final ActionManager actionManager = mock(ActionManager.class);
        final AtomicReference<GameTimeChangeListener> listener = captureListener(gameTimeService);
        final IntervalScheduler scheduler = new IntervalScheduler(mock(BetonQuestLogger.class), actionManager, gameTimeService);
        scheduler.addSchedule(schedule);
        scheduler.start(0L);
        listener.get().onTimeChange(TIME_SOURCE, world, start, start.plusHours(5), TIME_CHANGE_CAUSE);
        listener.get().onTimeChange(TIME_SOURCE, world, start.plusHours(5), start.plusHours(5).plusSeconds(3), TICK_CAUSE);
        scheduler.stop();
        scheduler.addSchedule(schedule);
        scheduler.start(0L);
        listener.get().onTimeChange(TIME_SOURCE, world, restarted, restarted.plusMinutes(30), TICK_CAUSE);
        verify(actionManager, never()).run(null, actions);
        listener.get().onTimeChange(TIME_SOURCE, world, restarted.plusMinutes(30), restarted.plusHours(1), TICK_CAUSE);

        verify(actionManager).run(null, actions);
    }
}
