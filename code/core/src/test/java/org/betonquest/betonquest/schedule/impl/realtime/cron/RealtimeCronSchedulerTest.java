package org.betonquest.betonquest.schedule.impl.realtime.cron;

import com.cronutils.model.time.ExecutionTime;
import org.betonquest.betonquest.api.identifier.ScheduleIdentifier;
import org.betonquest.betonquest.api.logger.BetonQuestLogger;
import org.betonquest.betonquest.api.schedule.CatchupStrategy;
import org.betonquest.betonquest.api.schedule.CronSchedule;
import org.betonquest.betonquest.api.service.action.ActionManager;
import org.betonquest.betonquest.schedule.LastExecutionCache;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.Optional;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

import static org.mockito.Mockito.*;

/**
 * Tests for the {@link RealtimeCronScheduler}.
 */
@ExtendWith(MockitoExtension.class)
class RealtimeCronSchedulerTest {

    /**
     * The current time used in the tests.
     */
    private final Instant now = Instant.now();

    /**
     * Mocked schedule id.
     */
    private final ScheduleIdentifier scheduleId = mock(ScheduleIdentifier.class);

    /**
     * Mocked logger.
     */
    @Mock
    private BetonQuestLogger logger;

    /**
     * Mocked BetonQuestAPI.
     */
    @Mock
    private ActionManager actionManager;

    @BeforeEach
    void setupScheduleId() {
        lenient().when(scheduleId.toString()).thenReturn("test.schedule");
    }

    private CronSchedule getSchedule(final CatchupStrategy catchupStrategy, final boolean shouldRunOnReboot) {
        final CronSchedule schedule = mock(CronSchedule.class);
        when(schedule.shouldRunOnReboot()).thenReturn(shouldRunOnReboot);
        when(schedule.getId()).thenReturn(scheduleId);
        when(schedule.getCatchup()).thenReturn(catchupStrategy);
        return schedule;
    }

    @SuppressWarnings("PMD.UnitTestContainsTooManyAsserts")
    @Test
    void start_without_schedules() {
        final LastExecutionCache cache = mock(LastExecutionCache.class);
        final RealtimeCronScheduler scheduler = spy(new RealtimeCronScheduler(logger, actionManager, cache));
        scheduler.start(now);

        verify(logger, times(1)).debug("Starting realtime scheduler.");
        verify(logger, times(1)).debug("Collecting reboot schedules...");
        verify(logger, times(1)).debug("Found '0' reboot schedules. They will be run on next server tick.");
        verify(logger, times(1)).debug("Found '0' missed schedule runs that will be caught up.");
        verify(logger, times(1)).debug("Realtime scheduler start complete.");
        verifyNoMoreInteractions(logger);
        verify(scheduler, never()).schedule(any(), any());
    }

    @SuppressWarnings("PMD.UnitTestContainsTooManyAsserts")
    @Test
    void start_with_reboot_schedules() {
        final LastExecutionCache cache = mock(LastExecutionCache.class);
        final RealtimeCronScheduler scheduler = new RealtimeCronScheduler(logger, actionManager, cache);
        final CronSchedule schedule = getSchedule(CatchupStrategy.NONE, true);

        final ExecutionTime executionTime = mock(ExecutionTime.class);
        when(executionTime.timeToNextExecution(any())).thenReturn(Optional.empty());
        when(schedule.getExecutionTime()).thenReturn(executionTime);

        scheduler.addSchedule(schedule);
        scheduler.start(now);

        verify(logger, times(1)).debug("Starting realtime scheduler.");
        verify(logger, times(1)).debug("Collecting reboot schedules...");
        verify(logger, times(1)).debug("Found '1' reboot schedules. They will be run on next server tick.");
        verify(logger, times(1)).debug(null, "Schedule 'test.schedule' runs its actions...");
        verify(logger, times(1)).debug("Found '0' missed schedule runs that will be caught up.");
        verify(logger, times(1)).debug("Realtime scheduler start complete.");
        verifyNoMoreInteractions(logger);
        verify(schedule, times(1)).getActions();
    }

    @SuppressWarnings("PMD.UnitTestContainsTooManyAsserts")
    @Test
    void start_with_missed_schedules_strategy_one() {
        final LastExecutionCache cache = mock(LastExecutionCache.class);
        final Instant lastExecution = now.minusSeconds(60);
        when(cache.getLastExecutionTime(scheduleId)).thenReturn(Optional.of(lastExecution));

        final RealtimeCronScheduler scheduler = new RealtimeCronScheduler(logger, actionManager, cache);
        final CronSchedule schedule = getSchedule(CatchupStrategy.ONE, false);
        final ExecutionTime executionTime = mock(ExecutionTime.class);
        final ZonedDateTime nextMissedExecution = lastExecution.plusSeconds(30).atZone(ZoneId.systemDefault());
        when(executionTime.nextExecution(any())).thenReturn(Optional.of(nextMissedExecution));
        when(schedule.getExecutionTime()).thenReturn(executionTime);
        scheduler.addSchedule(schedule);
        scheduler.start(now);

        verify(logger, times(1)).debug("Starting realtime scheduler.");
        verify(logger, times(1)).debug("Collecting reboot schedules...");
        verify(logger, times(1)).debug("Found '0' reboot schedules. They will be run on next server tick.");
        verify(logger, times(1)).debug(null, "Schedule 'test.schedule' run missed at '%s'.".formatted(nextMissedExecution));
        verify(logger, times(1)).debug("Found '1' missed schedule runs that will be caught up.");
        verify(logger, times(1)).debug("Running missed schedules to catch up...");
        verify(logger, times(1)).debug(null, "Schedule 'test.schedule' runs its actions...");
        verify(logger, times(1)).debug("Realtime scheduler start complete.");
        verifyNoMoreInteractions(logger);
        verify(schedule, times(1)).getActions();
    }

    @SuppressWarnings("PMD.UnitTestContainsTooManyAsserts")
    @Test
    void start_with_missed_schedules_strategy_all() {
        final LastExecutionCache cache = mock(LastExecutionCache.class);
        final Instant lastExecution = now.minusSeconds(65);
        when(cache.getLastExecutionTime(scheduleId)).thenReturn(Optional.of(lastExecution));

        final RealtimeCronScheduler scheduler = new RealtimeCronScheduler(logger, actionManager, cache);
        final CronSchedule schedule = getSchedule(CatchupStrategy.ALL, false);
        final ExecutionTime executionTime = mock(ExecutionTime.class);
        final ZonedDateTime nextMissedExecution1 = lastExecution.plusSeconds(20).atZone(ZoneId.systemDefault());
        final ZonedDateTime nextMissedExecution2 = lastExecution.plusSeconds(40).atZone(ZoneId.systemDefault());
        final ZonedDateTime nextMissedExecution3 = lastExecution.plusSeconds(60).atZone(ZoneId.systemDefault());
        final ZonedDateTime nextMissedExecution4 = lastExecution.plusSeconds(80).atZone(ZoneId.systemDefault());
        when(executionTime.nextExecution(any())).thenReturn(
                Optional.of(nextMissedExecution1),
                Optional.of(nextMissedExecution2),
                Optional.of(nextMissedExecution3),
                Optional.of(nextMissedExecution4));
        when(schedule.getExecutionTime()).thenReturn(executionTime);
        scheduler.addSchedule(schedule);
        scheduler.start(now);

        verify(logger, times(1)).debug("Starting realtime scheduler.");
        verify(logger, times(1)).debug("Collecting reboot schedules...");
        verify(logger, times(1)).debug("Found '0' reboot schedules. They will be run on next server tick.");
        verify(logger, times(1)).debug(null, "Schedule 'test.schedule' run missed at '%s'.".formatted(nextMissedExecution1));
        verify(logger, times(1)).debug(null, "Schedule 'test.schedule' run missed at '%s'.".formatted(nextMissedExecution2));
        verify(logger, times(1)).debug(null, "Schedule 'test.schedule' run missed at '%s'.".formatted(nextMissedExecution3));
        verify(logger, times(1)).debug("Found '3' missed schedule runs that will be caught up.");
        verify(logger, times(1)).debug("Running missed schedules to catch up...");
        verify(logger, times(3)).debug(null, "Schedule 'test.schedule' runs its actions...");
        verify(logger, times(1)).debug("Realtime scheduler start complete.");
        verifyNoMoreInteractions(logger);
        verify(schedule, times(3)).getActions();
    }

    @SuppressWarnings("PMD.UnitTestContainsTooManyAsserts")
    @Test
    void start_without_missed_schedules_strategy_all() {
        final LastExecutionCache cache = mock(LastExecutionCache.class);
        final Instant lastExecution = now.minusSeconds(40);
        when(cache.getLastExecutionTime(scheduleId)).thenReturn(Optional.of(lastExecution));

        final RealtimeCronScheduler scheduler = new RealtimeCronScheduler(logger, actionManager, cache);
        final CronSchedule schedule = getSchedule(CatchupStrategy.ALL, false);
        final ExecutionTime executionTime = mock(ExecutionTime.class);
        final ZonedDateTime nextExecution = now.plusSeconds(20).atZone(ZoneId.systemDefault());
        when(executionTime.nextExecution(any())).thenReturn(Optional.of(nextExecution));
        when(schedule.getExecutionTime()).thenReturn(executionTime);
        scheduler.addSchedule(schedule);
        scheduler.start(now);

        verify(logger, times(1)).debug("Starting realtime scheduler.");
        verify(logger, times(1)).debug("Collecting reboot schedules...");
        verify(logger, times(1)).debug("Found '0' reboot schedules. They will be run on next server tick.");
        verify(logger, times(1)).debug("Found '0' missed schedule runs that will be caught up.");
        verify(logger, times(1)).debug("Realtime scheduler start complete.");
        verifyNoMoreInteractions(logger);
        verify(schedule, never()).getActions();
    }

    @Test
    // TODO version switch:
    //  Remove suppression PMD.CloseResource when only Java 21 is supported
    @SuppressWarnings({"PMD.DoNotUseThreads", "PMD.UnitTestContainsTooManyAsserts"})
    void start_schedule() {
        final Duration duration = Duration.ofSeconds(20);
        final LastExecutionCache cache = mock(LastExecutionCache.class);
        final ScheduledExecutorService executorService = mock(ScheduledExecutorService.class);
        when(executorService.schedule(any(Runnable.class), eq(duration.toMillis()), eq(TimeUnit.MILLISECONDS))).then(invocation -> {
            final Runnable runnable = invocation.getArgument(0);
            runnable.run();
            return null;
        });
        final RealtimeCronScheduler scheduler = new RealtimeCronScheduler(logger, actionManager, () -> executorService, cache);
        final CronSchedule schedule = getSchedule(CatchupStrategy.NONE, false);
        final ExecutionTime executionTime = mock(ExecutionTime.class);
        when(executionTime.timeToNextExecution(any())).thenReturn(
                Optional.of(duration),
                Optional.of(duration),
                Optional.of(duration),
                Optional.empty());
        when(schedule.getExecutionTime()).thenReturn(executionTime);
        scheduler.addSchedule(schedule);
        scheduler.start(now);

        verify(logger, times(1)).debug("Starting realtime scheduler.");
        verify(logger, times(1)).debug("Collecting reboot schedules...");
        verify(logger, times(1)).debug("Found '0' reboot schedules. They will be run on next server tick.");
        verify(logger, times(1)).debug("Found '0' missed schedule runs that will be caught up.");
        verify(logger, times(3)).debug(null, "Schedule 'test.schedule' runs its actions...");
        verify(logger, times(1)).debug("Realtime scheduler start complete.");
        verifyNoMoreInteractions(logger);
        verify(schedule, times(3)).getActions();
    }
}
