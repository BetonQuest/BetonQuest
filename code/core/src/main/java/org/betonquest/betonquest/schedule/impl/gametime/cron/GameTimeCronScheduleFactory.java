package org.betonquest.betonquest.schedule.impl.gametime.cron;

import com.cronutils.model.Cron;
import com.cronutils.model.time.ExecutionTime;
import com.cronutils.parser.CronParser;
import org.betonquest.betonquest.api.QuestException;
import org.betonquest.betonquest.api.identifier.ScheduleIdentifier;
import org.betonquest.betonquest.api.instruction.section.SectionInstruction;
import org.betonquest.betonquest.api.schedule.CronSchedule;
import org.betonquest.betonquest.schedule.impl.gametime.GameTimeScheduleFactory;
import org.bukkit.plugin.Plugin;

/**
 * Creates cron schedules evaluated against a world's game time.
 */
public class GameTimeCronScheduleFactory extends GameTimeScheduleFactory<GameTimeCronSchedule> {

    /**
     * Creates a factory for game-time cron schedules.
     *
     * @param plugin BetonQuest plugin instance
     */
    public GameTimeCronScheduleFactory(final Plugin plugin) {
        super(plugin);
    }

    @Override
    public GameTimeCronSchedule createNewInstance(final ScheduleIdentifier scheduleID, final SectionInstruction instruction) throws QuestException {
        final GameTimeScheduleData data = parseGameTimeData(instruction);
        try {
            final Cron cron = new CronParser(CronSchedule.DEFAULT_CRON_DEFINITION).parse(data.scheduleData().time()).validate();
            final ExecutionTime executionTime = ExecutionTime.forCron(cron);
            return new GameTimeCronSchedule(scheduleID, data.scheduleData().actions(), data.scheduleData().catchup(), cron,
                    executionTime, data.config());
        } catch (final IllegalArgumentException e) {
            throw new QuestException("Time is no valid cron syntax: '%s'".formatted(data.scheduleData().time()), e);
        }
    }
}
