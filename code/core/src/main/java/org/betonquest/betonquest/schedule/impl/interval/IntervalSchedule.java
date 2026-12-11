package org.betonquest.betonquest.schedule.impl.interval;

import org.betonquest.betonquest.api.identifier.ActionIdentifier;
import org.betonquest.betonquest.api.identifier.ScheduleIdentifier;
import org.betonquest.betonquest.api.schedule.AbstractSchedule;
import org.betonquest.betonquest.api.schedule.CatchupStrategy;
import org.betonquest.betonquest.schedule.impl.gametime.GameTimeScheduleConfig;
import org.jetbrains.annotations.Nullable;

import java.time.Duration;
import java.util.List;
import java.util.Optional;

/**
 * A fixed interval schedule using either elapsed real time or a game-time source.
 */
public class IntervalSchedule extends AbstractSchedule {

    /**
     * Delay between executions.
     */
    private final Duration period;

    /**
     * Whether the first execution happens during activation.
     */
    private final boolean runImmediately;

    /**
     * Game-time settings, or {@code null} for realtime.
     */
    @Nullable
    private final GameTimeScheduleConfig timeConfig;

    /**
     * Creates an interval schedule.
     *
     * @param scheduleID     schedule identifier
     * @param actions        actions to execute
     * @param catchup        catch-up strategy, ignored by the interval scheduler
     * @param interval       interval duration
     * @param immediate      whether to execute on activation
     * @param gameTimeConfig optional game-time configuration; empty for realtime
     */
    public IntervalSchedule(final ScheduleIdentifier scheduleID, final List<ActionIdentifier> actions,
                            final CatchupStrategy catchup, final Duration interval, final boolean immediate,
                            @Nullable final GameTimeScheduleConfig gameTimeConfig) {
        super(scheduleID, actions, catchup);
        this.period = interval;
        this.runImmediately = immediate;
        this.timeConfig = gameTimeConfig;
    }

    /**
     * Gets the configured interval duration.
     *
     * @return the duration between executions
     */
    public Duration interval() {
        return period;
    }

    /**
     * Checks whether the schedule runs immediately after activation.
     *
     * @return whether the first execution happens on activation
     */
    public boolean immediate() {
        return runImmediately;
    }

    /**
     * Gets the game-time configuration, or an empty value for realtime.
     *
     * @return the game-time configuration, if one is configured
     */
    public Optional<GameTimeScheduleConfig> gameTimeConfig() {
        return Optional.ofNullable(timeConfig);
    }
}
