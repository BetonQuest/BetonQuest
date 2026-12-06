package org.betonquest.betonquest.schedule.impl.interval;

import org.betonquest.betonquest.api.identifier.ScheduleIdentifier;
import org.betonquest.betonquest.api.logger.BetonQuestLogger;
import org.betonquest.betonquest.api.schedule.AbstractScheduler;
import org.betonquest.betonquest.api.service.action.ActionManager;
import org.betonquest.betonquest.api.service.schedule.GameTimeService;
import org.betonquest.betonquest.schedule.impl.gametime.GameTimeScheduleConfig;
import org.bukkit.World;
import org.jetbrains.annotations.Nullable;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;
import java.util.function.Supplier;

/**
 * Runs fixed realtime and game-time interval schedules.
 */
@SuppressWarnings("PMD.DoNotUseThreads")
public class IntervalScheduler extends AbstractScheduler<IntervalSchedule, Long> {

    /**
     * Service that supplies world time and time-change events.
     */
    private final GameTimeService gameTimeService;

    /**
     * Supplies an executor for realtime intervals on each activation.
     */
    private final Supplier<ScheduledExecutorService> executorSupplier;

    /**
     * Active realtime tasks.
     */
    private final Map<ScheduleIdentifier, ScheduledFuture<?>> realtimeTasks;

    /**
     * Next scheduled game-time execution for each interval.
     */
    private final Map<ScheduleIdentifier, LocalDateTime> nextGameTimes;

    /**
     * Realtime executor for the current activation.
     */
    @Nullable
    private ScheduledExecutorService realtimeExecutor;

    /**
     * Creates an interval scheduler with a default realtime executor.
     *
     * @param log             logger used by the scheduler
     * @param actionManager   executes scheduled actions
     * @param gameTimeService provides game time and time-change events
     */
    public IntervalScheduler(final BetonQuestLogger log, final ActionManager actionManager, final GameTimeService gameTimeService) {
        this(log, actionManager, gameTimeService, Executors::newSingleThreadScheduledExecutor);
    }

    /**
     * Creates an interval scheduler with a supplied realtime executor.
     *
     * @param log              logger used by the scheduler
     * @param actionManager    executes scheduled actions
     * @param gameTimeService  provides game time and time-change events
     * @param executorSupplier supplies the realtime executor on activation
     */
    public IntervalScheduler(final BetonQuestLogger log, final ActionManager actionManager, final GameTimeService gameTimeService,
                             final Supplier<ScheduledExecutorService> executorSupplier) {
        super(log, actionManager);
        this.gameTimeService = gameTimeService;
        this.executorSupplier = executorSupplier;
        realtimeTasks = new HashMap<>();
        nextGameTimes = new HashMap<>();
        gameTimeService.addTimeChangeListener(this::onTimeChange);
    }

    @Override
    public void start(final Long now) {
        super.start(now);
        for (final IntervalSchedule schedule : schedules.values()) {
            if (schedule.gameTimeConfig().isEmpty()) {
                startRealtime(schedule);
            } else {
                startGameTime(schedule);
            }
        }
    }

    @Override
    protected Long getNow() {
        return System.currentTimeMillis();
    }

    @Override
    public void stop() {
        realtimeTasks.values().forEach(task -> task.cancel(false));
        realtimeTasks.clear();
        if (realtimeExecutor != null) {
            realtimeExecutor.shutdownNow();
            realtimeExecutor = null;
        }
        nextGameTimes.clear();
        super.stop();
    }

    private void startRealtime(final IntervalSchedule schedule) {
        if (realtimeExecutor == null) {
            realtimeExecutor = executorSupplier.get();
        }
        final long period = schedule.interval().toMillis();
        final long initialDelay = schedule.immediate() ? 0L : period;
        final ScheduledFuture<?> task = realtimeExecutor.scheduleAtFixedRate(() -> executeActions(schedule), initialDelay,
                period, TimeUnit.MILLISECONDS);
        realtimeTasks.put(schedule.getId(), task);
    }

    private void startGameTime(final IntervalSchedule schedule) {
        final GameTimeScheduleConfig config = schedule.gameTimeConfig().orElseThrow();
        final LocalDateTime currentTime = config.currentTime(gameTimeService);
        if (schedule.immediate()) {
            executeActions(schedule);
        }
        nextGameTimes.put(schedule.getId(), currentTime.plus(schedule.interval()));
    }

    private void onTimeChange(final String source, final World world, final LocalDateTime previousTime,
                              final LocalDateTime currentTime, final String cause) {
        if (!isRunning()) {
            return;
        }
        for (final IntervalSchedule schedule : schedules.values()) {
            handleTimeChange(schedule, source, world, previousTime, currentTime, cause);
        }
    }

    private void handleTimeChange(final IntervalSchedule schedule, final String source, final World world,
                                  final LocalDateTime previousTime, final LocalDateTime currentTime, final String cause) {
        final Optional<GameTimeScheduleConfig> configOptional = schedule.gameTimeConfig();
        if (configOptional.isEmpty()) {
            return;
        }
        final GameTimeScheduleConfig config = configOptional.orElseThrow();
        if (!config.source().equals(source) || !config.world().getUID().equals(world.getUID())) {
            return;
        }
        final LocalDateTime nextExecution = nextGameTimes.get(schedule.getId());
        final LocalDateTime schedulePrevious = config.adjustTime(previousTime);
        final LocalDateTime scheduleCurrent = config.adjustTime(currentTime);
        if (nextExecution == null || scheduleCurrent.isBefore(schedulePrevious) || scheduleCurrent.isBefore(nextExecution)) {
            return;
        }
        if (!config.skip().contains(cause)) {
            executeActions(schedule);
        }
        advanceNextExecution(schedule, nextExecution, scheduleCurrent);
    }

    private void advanceNextExecution(final IntervalSchedule schedule, final LocalDateTime nextExecution,
                                      final LocalDateTime scheduleCurrent) {
        final long periodMillis = schedule.interval().toMillis();
        final long elapsedPeriods = Duration.between(nextExecution, scheduleCurrent).toMillis() / periodMillis + 1L;
        nextGameTimes.put(schedule.getId(), nextExecution.plus(Duration.ofMillis(elapsedPeriods * periodMillis)));
    }
}
