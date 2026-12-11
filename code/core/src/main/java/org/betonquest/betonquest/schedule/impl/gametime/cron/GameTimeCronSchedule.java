package org.betonquest.betonquest.schedule.impl.gametime.cron;

import com.cronutils.model.Cron;
import com.cronutils.model.time.ExecutionTime;
import org.betonquest.betonquest.api.identifier.ActionIdentifier;
import org.betonquest.betonquest.api.identifier.ScheduleIdentifier;
import org.betonquest.betonquest.api.schedule.CatchupStrategy;
import org.betonquest.betonquest.api.schedule.CronSchedule;
import org.betonquest.betonquest.schedule.impl.gametime.GameTimeSchedule;
import org.betonquest.betonquest.schedule.impl.gametime.GameTimeScheduleConfig;

import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;

/**
 * A cron schedule evaluated against a configured world's game time.
 */
public class GameTimeCronSchedule extends CronSchedule implements GameTimeSchedule {

    /**
     * World and calendar settings for this schedule.
     */
    private final GameTimeScheduleConfig gameTimeConfig;

    /**
     * Creates a game-time cron schedule.
     *
     * @param scheduleID    schedule identifier
     * @param actions       actions to execute
     * @param catchup       missed-run strategy
     * @param cron          parsed cron expression
     * @param executionTime cron execution calculator
     * @param config        world and time-source configuration
     */
    public GameTimeCronSchedule(final ScheduleIdentifier scheduleID, final List<ActionIdentifier> actions,
                                final CatchupStrategy catchup, final Cron cron, final ExecutionTime executionTime,
                                final GameTimeScheduleConfig config) {
        super(scheduleID, actions, catchup, cron, executionTime);
        this.gameTimeConfig = config;
    }

    @Override
    public GameTimeScheduleConfig config() {
        return gameTimeConfig;
    }

    @Override
    public Optional<LocalDateTime> nextExecutionAfter(final LocalDateTime time) {
        return getExecutionTime().nextExecution(time.atZone(ZoneOffset.UTC)).map(next -> next.withZoneSameInstant(ZoneOffset.UTC).toLocalDateTime());
    }
}
