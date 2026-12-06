package org.betonquest.betonquest.schedule.impl.gametime;

import org.betonquest.betonquest.api.identifier.ScheduleIdentifier;
import org.betonquest.betonquest.api.logger.BetonQuestLogger;
import org.betonquest.betonquest.api.schedule.AbstractScheduler;
import org.betonquest.betonquest.api.schedule.CatchupStrategy;
import org.betonquest.betonquest.api.service.action.ActionManager;
import org.betonquest.betonquest.api.service.schedule.GameTimeService;
import org.betonquest.betonquest.api.service.schedule.ScheduleManager;
import org.bukkit.World;

import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Runs schedules from world-time changes and applies catch-up and cause filtering.
 *
 * @param <S> schedule type handled by this scheduler
 */
public abstract class GameTimeScheduler<S extends GameTimeSchedule> extends AbstractScheduler<S, LocalDateTime> {

    /**
     * Cause used for ordinary world-time progression.
     */
    private static final String TICK_CAUSE = "tick";

    /**
     * Manager state key containing the last game-time cursor.
     */
    private static final String STATE_KEY = "game-time-last-run";

    /**
     * Service that supplies world time and time-change events.
     */
    private final GameTimeService gameTimeService;

    /**
     * Manager used to persist schedule state.
     */
    private final ScheduleManager scheduleManager;

    /**
     * In-memory time cursor for each loaded schedule.
     */
    private final Map<ScheduleIdentifier, LocalDateTime> lastTimes;

    /**
     * Creates a scheduler using the shared game-time service and schedule-state manager.
     *
     * @param log             logger used by the scheduler
     * @param actionManager   executes scheduled actions
     * @param gameTimeService provides world time and time-change events
     * @param scheduleManager stores schedule state
     */
    protected GameTimeScheduler(final BetonQuestLogger log, final ActionManager actionManager,
                                final GameTimeService gameTimeService, final ScheduleManager scheduleManager) {
        super(log, actionManager);
        this.gameTimeService = gameTimeService;
        this.scheduleManager = scheduleManager;
        lastTimes = new HashMap<>();
        gameTimeService.addTimeChangeListener(this::onTimeChange);
    }

    @Override
    public void start(final LocalDateTime now) {
        super.start(now);
        for (final S schedule : schedules.values()) {
            final ScheduleIdentifier scheduleId = schedule.getId();
            final LocalDateTime currentTime = schedule.config().currentTime(gameTimeService);
            final Optional<LocalDateTime> previousTime = scheduleManager.getState(scheduleId, STATE_KEY).flatMap(value -> {
                try {
                    return Optional.of(LocalDateTime.parse(value));
                } catch (final DateTimeParseException e) {
                    return Optional.empty();
                }
            });
            if (previousTime.isPresent()) {
                processMissed(schedule, previousTime.get(), currentTime, schedule.getCatchup());
                scheduleManager.setState(scheduleId, STATE_KEY, currentTime.toString());
            }
            lastTimes.put(scheduleId, currentTime);
        }
    }

    @Override
    protected LocalDateTime getNow() {
        return LocalDateTime.now();
    }

    @Override
    public void stop() {
        super.stop();
        lastTimes.clear();
    }

    private void onTimeChange(final String source, final World world, final LocalDateTime previousTime,
                              final LocalDateTime currentTime, final String cause) {
        if (!isRunning()) {
            return;
        }
        for (final S schedule : schedules.values()) {
            final GameTimeScheduleConfig config = schedule.config();
            if (!config.source().equals(source) || !config.world().getUID().equals(world.getUID())) {
                continue;
            }
            final ScheduleIdentifier scheduleId = schedule.getId();
            final LocalDateTime scheduleCurrent = config.adjustTime(currentTime);
            final LocalDateTime schedulePrevious = lastTimes.getOrDefault(scheduleId, config.adjustTime(previousTime));
            if (config.skip().contains(cause)) {
                scheduleManager.setState(scheduleId, STATE_KEY, scheduleCurrent.toString());
            } else if (TICK_CAUSE.equals(cause)) {
                processAll(schedule, schedulePrevious, scheduleCurrent);
            } else {
                processMissed(schedule, schedulePrevious, scheduleCurrent, schedule.getCatchup());
                scheduleManager.setState(scheduleId, STATE_KEY, scheduleCurrent.toString());
            }
            lastTimes.put(scheduleId, scheduleCurrent);
        }
    }

    private void processMissed(final S schedule, final LocalDateTime previousTime, final LocalDateTime currentTime,
                               final CatchupStrategy catchup) {
        if (catchup == CatchupStrategy.NONE || !currentTime.isAfter(previousTime)) {
            return;
        }
        final List<LocalDateTime> missedExecutions = findMissedExecutions(schedule, previousTime, currentTime);
        final List<LocalDateTime> executions = catchup == CatchupStrategy.ONE && !missedExecutions.isEmpty()
                ? List.of(missedExecutions.get(0)) : missedExecutions;
        executions.forEach(ignored -> executeActions(schedule));
    }

    private void processAll(final S schedule, final LocalDateTime previousTime, final LocalDateTime currentTime) {
        if (!currentTime.isAfter(previousTime)) {
            return;
        }
        final List<LocalDateTime> missedExecutions = findMissedExecutions(schedule, previousTime, currentTime);
        missedExecutions.forEach(ignored -> executeActions(schedule));
        if (!missedExecutions.isEmpty()) {
            scheduleManager.setState(schedule.getId(), STATE_KEY, currentTime.toString());
        }
    }

    private List<LocalDateTime> findMissedExecutions(final S schedule, final LocalDateTime previousTime,
                                                     final LocalDateTime currentTime) {
        final List<LocalDateTime> missedExecutions = new ArrayList<>();
        LocalDateTime cursor = previousTime;
        Optional<LocalDateTime> next = schedule.nextExecutionAfter(cursor);
        while (next.isPresent() && !next.get().isAfter(currentTime)) {
            missedExecutions.add(next.get());
            cursor = next.get();
            next = schedule.nextExecutionAfter(cursor);
        }
        return missedExecutions;
    }
}
