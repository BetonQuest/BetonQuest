package org.betonquest.betonquest.schedule.impl.gametime.cron;

import org.betonquest.betonquest.api.logger.BetonQuestLogger;
import org.betonquest.betonquest.api.service.action.ActionManager;
import org.betonquest.betonquest.api.service.schedule.GameTimeService;
import org.betonquest.betonquest.api.service.schedule.ScheduleManager;
import org.betonquest.betonquest.schedule.impl.gametime.GameTimeScheduler;

import java.time.LocalDateTime;

/**
 * Runs registered game-time cron schedules.
 */
public class GameTimeCronScheduler extends GameTimeScheduler<GameTimeCronSchedule> {

    /**
     * Flag that states if this start is a reboot (true) or only a reload (false).
     */
    private boolean reboot = true;

    /**
     * Creates a scheduler for game-time cron schedules.
     *
     * @param log             logger used by the scheduler
     * @param actionManager   executes scheduled actions
     * @param gameTimeService provides game time and time-change events
     * @param scheduleManager stores schedule state
     */
    public GameTimeCronScheduler(final BetonQuestLogger log, final ActionManager actionManager,
                                 final GameTimeService gameTimeService, final ScheduleManager scheduleManager) {
        super(log, actionManager, gameTimeService, scheduleManager);
    }

    @Override
    public void start(final LocalDateTime now) {
        if (reboot) {
            reboot = false;
            schedules.values().stream().filter(GameTimeCronSchedule::shouldRunOnReboot).forEach(this::executeActions);
        }
        super.start(now);
    }
}
