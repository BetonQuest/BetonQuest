package org.betonquest.betonquest.schedule.impl.realtime.daily;

import org.betonquest.betonquest.api.identifier.ScheduleIdentifier;
import org.betonquest.betonquest.api.logger.BetonQuestLogger;
import org.betonquest.betonquest.api.schedule.CatchupStrategy;
import org.betonquest.betonquest.api.service.action.ActionManager;
import org.betonquest.betonquest.schedule.LastExecutionCache;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.invocation.Invocation;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.stubbing.Answer;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Optional;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

import static org.mockito.Mockito.*;

/**
 * Tests for the {@link RealtimeDailyScheduler}.
 */
// TODO version switch:
//  Remove suppression PMD.CloseResource when only Java 21 is supported
@SuppressWarnings("PMD.DoNotUseThreads")
@ExtendWith(MockitoExtension.class)
class RealtimeDailySchedulerTest {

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

    private RealtimeDailySchedule getSchedule(final CatchupStrategy catchupStrategy) {
        final RealtimeDailySchedule schedule = mock(RealtimeDailySchedule.class);

        when(schedule.getId()).thenReturn(scheduleId);
        when(schedule.getCatchup()).thenReturn(catchupStrategy);

        return schedule;
    }

    @SuppressWarnings("PMD.UnitTestContainsTooManyAsserts")
    @Test
    void start_without_schedules() {
        final LastExecutionCache cache = mock(LastExecutionCache.class);
        final RealtimeDailyScheduler scheduler = spy(new RealtimeDailyScheduler(logger, actionManager, cache));
        scheduler.start(now);

        verify(cache).cacheStartupTime(eq(now), any());
        verify(logger, times(1)).debug("Starting simple scheduler.");
        verify(logger, times(1)).debug("Collecting missed schedules...");
        verify(logger, times(1)).debug("Found '0' missed schedule runs that will be caught up.");
        verify(logger, times(1)).debug("Simple scheduler start complete.");
        verifyNoMoreInteractions(logger);
        verify(scheduler, never()).schedule(any(), any());
    }

    @SuppressWarnings("PMD.UnitTestContainsTooManyAsserts")
    @Test
    void start_with_missed_schedules_strategy_one() {
        final LastExecutionCache cache = mock(LastExecutionCache.class);
        final Instant lastExecution = now.minus(2, ChronoUnit.DAYS).plusSeconds(60);
        final Instant nextMissedExecution = lastExecution.plus(1, ChronoUnit.DAYS);
        when(cache.getLastExecutionTime(scheduleId)).thenReturn(Optional.of(lastExecution));
        final ScheduledExecutorService executorService = mock(ScheduledExecutorService.class);
        final RealtimeDailyScheduler scheduler = new RealtimeDailyScheduler(logger, actionManager, () -> executorService, cache);
        final RealtimeDailySchedule schedule = getSchedule(CatchupStrategy.ONE);
        when(schedule.getNextExecution(any())).thenReturn(nextMissedExecution);
        scheduler.addSchedule(schedule);
        scheduler.start(now);

        verify(logger, times(1)).debug("Starting simple scheduler.");
        verify(logger, times(1)).debug("Collecting missed schedules...");
        verify(logger, times(1)).debug(null, "Schedule 'test.schedule' run missed at '%s'.".formatted(nextMissedExecution));
        verify(logger, times(1)).debug("Found '1' missed schedule runs that will be caught up.");
        verify(logger, times(1)).debug("Running missed schedules to catch up...");
        verify(logger, times(1)).debug(null, "Schedule 'test.schedule' runs its actions...");
        verify(logger, times(1)).debug("Simple scheduler start complete.");
        verifyNoMoreInteractions(logger);
        verify(schedule, times(1)).getActions();
    }

    @SuppressWarnings("PMD.UnitTestContainsTooManyAsserts")
    @Test
    void start_with_missed_schedules_strategy_all() {
        final LastExecutionCache cache = mock(LastExecutionCache.class);
        final Instant lastExecution = now.minus(4, ChronoUnit.DAYS).plusSeconds(60);
        final Instant nextMissedExecution1 = lastExecution.plus(1, ChronoUnit.DAYS);
        final Instant nextMissedExecution2 = lastExecution.plus(2, ChronoUnit.DAYS);
        final Instant nextMissedExecution3 = lastExecution.plus(3, ChronoUnit.DAYS);
        when(cache.getLastExecutionTime(scheduleId)).thenReturn(Optional.of(lastExecution));
        final ScheduledExecutorService executorService = mock(ScheduledExecutorService.class);
        final RealtimeDailyScheduler scheduler = new RealtimeDailyScheduler(logger, actionManager, () -> executorService, cache);
        final RealtimeDailySchedule schedule = getSchedule(CatchupStrategy.ALL);
        when(schedule.getNextExecution(any())).thenReturn(nextMissedExecution1, nextMissedExecution2, nextMissedExecution3);
        scheduler.addSchedule(schedule);
        scheduler.start(now);

        verify(logger, times(1)).debug("Starting simple scheduler.");
        verify(logger, times(1)).debug("Collecting missed schedules...");
        verify(logger, times(1)).debug(null, "Schedule 'test.schedule' run missed at '%s'.".formatted(nextMissedExecution1));
        verify(logger, times(1)).debug(null, "Schedule 'test.schedule' run missed at '%s'.".formatted(nextMissedExecution2));
        verify(logger, times(1)).debug(null, "Schedule 'test.schedule' run missed at '%s'.".formatted(nextMissedExecution3));
        verify(logger, times(1)).debug("Found '3' missed schedule runs that will be caught up.");
        verify(logger, times(1)).debug("Running missed schedules to catch up...");
        verify(logger, times(3)).debug(null, "Schedule 'test.schedule' runs its actions...");
        verify(logger, times(1)).debug("Simple scheduler start complete.");
        verifyNoMoreInteractions(logger);
        verify(schedule, times(3)).getActions();
    }

    @SuppressWarnings("PMD.UnitTestContainsTooManyAsserts")
    @Test
    void start_without_missed_schedules_strategy_all() {
        final LastExecutionCache cache = mock(LastExecutionCache.class);
        final Instant lastExecution = now.minus(1, ChronoUnit.DAYS).plus(1, ChronoUnit.HOURS);
        final Instant nextExecution = lastExecution.plus(1, ChronoUnit.DAYS);
        when(cache.getLastExecutionTime(scheduleId)).thenReturn(Optional.of(lastExecution));
        final ScheduledExecutorService executorService = mock(ScheduledExecutorService.class);
        final RealtimeDailyScheduler scheduler = new RealtimeDailyScheduler(logger, actionManager, () -> executorService, cache);
        final RealtimeDailySchedule schedule = getSchedule(CatchupStrategy.ALL);
        when(schedule.getNextExecution(any())).thenReturn(nextExecution);
        scheduler.addSchedule(schedule);
        scheduler.start(now);

        verify(logger, times(1)).debug("Starting simple scheduler.");
        verify(logger, times(1)).debug("Collecting missed schedules...");
        verify(logger, times(1)).debug("Found '0' missed schedule runs that will be caught up.");
        verify(logger, times(1)).debug("Simple scheduler start complete.");
        verifyNoMoreInteractions(logger);
        verify(schedule, never()).getActions();
    }

    @SuppressWarnings("PMD.UnitTestContainsTooManyAsserts")
    @Test
    void start_with_irregular_last_execution() {
        final LastExecutionCache cache = mock(LastExecutionCache.class);
        final Instant firstStartup = now.minus(1, ChronoUnit.DAYS).minus(3, ChronoUnit.HOURS);
        final Instant missedExecution = now.minus(6, ChronoUnit.HOURS);
        when(cache.getLastExecutionTime(scheduleId)).thenReturn(Optional.of(firstStartup));
        final ScheduledExecutorService executorService = mock(ScheduledExecutorService.class);
        final RealtimeDailyScheduler scheduler = new RealtimeDailyScheduler(logger, actionManager, () -> executorService, cache);
        final RealtimeDailySchedule schedule = getSchedule(CatchupStrategy.ALL);
        when(schedule.getNextExecution(any())).thenReturn(missedExecution);
        scheduler.addSchedule(schedule);
        scheduler.start(now);

        verify(logger, times(1)).debug("Starting simple scheduler.");
        verify(logger, times(1)).debug("Collecting missed schedules...");
        verify(logger, times(1)).debug(null, "Schedule 'test.schedule' run missed at '%s'.".formatted(missedExecution));
        verify(logger, times(1)).debug("Found '1' missed schedule runs that will be caught up.");
        verify(logger, times(1)).debug("Running missed schedules to catch up...");
        verify(logger, times(1)).debug(null, "Schedule 'test.schedule' runs its actions...");
        verify(logger, times(1)).debug("Simple scheduler start complete.");
        verifyNoMoreInteractions(logger);
        verify(schedule, times(1)).getActions();
    }

    @SuppressWarnings("PMD.UnitTestContainsTooManyAsserts")
    @Test
    void start_schedule() {
        final LastExecutionCache cache = mock(LastExecutionCache.class);
        final Instant nextExecution1 = now;
        final Instant nextExecution2 = nextExecution1.plus(1, ChronoUnit.DAYS);
        final Instant nextExecution3 = nextExecution1.plus(2, ChronoUnit.DAYS);
        final Instant nextExecution4 = nextExecution1.plus(3, ChronoUnit.DAYS);
        final ScheduledExecutorService executorService = mock(ScheduledExecutorService.class);
        final Answer<Invocation> answer = invocation -> {
            ((Runnable) invocation.getArgument(0)).run();
            return null;
        };
        when(executorService.schedule(any(Runnable.class), anyLong(), eq(TimeUnit.MILLISECONDS))).then(answer).then(answer).then(answer).then(invocation -> null);
        final RealtimeDailyScheduler scheduler = new RealtimeDailyScheduler(logger, actionManager, () -> executorService, cache);
        final RealtimeDailySchedule schedule = getSchedule(CatchupStrategy.NONE);
        when(schedule.getNextExecution(any())).thenReturn(nextExecution1, nextExecution2, nextExecution3, nextExecution4);
        scheduler.addSchedule(schedule);
        scheduler.start(now);

        verify(cache).cacheStartupTime(eq(now), any());
        verify(logger, times(1)).debug("Starting simple scheduler.");
        verify(logger, times(1)).debug("Collecting missed schedules...");
        verify(logger, times(1)).debug("Found '0' missed schedule runs that will be caught up.");
        verify(logger, times(3)).debug(null, "Schedule 'test.schedule' runs its actions...");
        verify(logger, times(1)).debug("Simple scheduler start complete.");
        verifyNoMoreInteractions(logger);
        verify(schedule, times(3)).getActions();
    }
}
