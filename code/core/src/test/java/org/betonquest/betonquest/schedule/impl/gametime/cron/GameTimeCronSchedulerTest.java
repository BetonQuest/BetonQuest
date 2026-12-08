package org.betonquest.betonquest.schedule.impl.gametime.cron;

import com.cronutils.model.Cron;
import com.cronutils.model.time.ExecutionTime;
import com.cronutils.parser.CronParser;
import org.betonquest.betonquest.api.identifier.ActionIdentifier;
import org.betonquest.betonquest.api.identifier.ScheduleIdentifier;
import org.betonquest.betonquest.api.logger.BetonQuestLogger;
import org.betonquest.betonquest.api.schedule.CatchupStrategy;
import org.betonquest.betonquest.api.schedule.CronSchedule;
import org.betonquest.betonquest.api.service.action.ActionManager;
import org.betonquest.betonquest.api.service.schedule.GameTimeService;
import org.betonquest.betonquest.api.service.schedule.ScheduleManager;
import org.betonquest.betonquest.schedule.impl.gametime.GameTimeScheduleConfig;
import org.bukkit.World;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.mockito.Mockito.*;

class GameTimeCronSchedulerTest {

    @Test
    void runs_reboot_schedule_only_on_initial_start() {
        final World world = mock(World.class);
        final LocalDateTime now = LocalDateTime.of(0, 1, 1, 0, 0);
        final GameTimeService gameTimeService = mock(GameTimeService.class);
        when(gameTimeService.getTime("minecraft", world)).thenReturn(now);
        final ScheduleIdentifier scheduleIdentifier = mock(ScheduleIdentifier.class);
        final List<ActionIdentifier> actions = List.of(mock(ActionIdentifier.class));
        final Cron cron = new CronParser(CronSchedule.REBOOT_CRON_DEFINITION).parse("@reboot").validate();
        final GameTimeCronSchedule schedule = new GameTimeCronSchedule(scheduleIdentifier, actions, CatchupStrategy.NONE,
                cron, ExecutionTime.forCron(cron),
                new GameTimeScheduleConfig(world, "minecraft", LocalDate.of(0, 1, 1), Set.of()));
        final ScheduleManager scheduleManager = mock(ScheduleManager.class);
        when(scheduleManager.getState(scheduleIdentifier, "game-time-last-run")).thenReturn(Optional.empty());
        final ActionManager actionManager = mock(ActionManager.class);
        final GameTimeCronScheduler scheduler = new GameTimeCronScheduler(mock(BetonQuestLogger.class), actionManager,
                gameTimeService, scheduleManager);
        scheduler.addSchedule(schedule);

        scheduler.start(now);
        scheduler.stop();
        scheduler.addSchedule(schedule);
        scheduler.start(now);

        verify(actionManager, times(1)).run(null, actions);
    }
}
