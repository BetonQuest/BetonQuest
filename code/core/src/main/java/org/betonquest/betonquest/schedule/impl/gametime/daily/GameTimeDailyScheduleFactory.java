package org.betonquest.betonquest.schedule.impl.gametime.daily;

import org.betonquest.betonquest.api.QuestException;
import org.betonquest.betonquest.api.identifier.ScheduleIdentifier;
import org.betonquest.betonquest.api.instruction.section.SectionInstruction;
import org.betonquest.betonquest.schedule.impl.gametime.GameTimeScheduleFactory;
import org.bukkit.plugin.Plugin;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

/**
 * Creates daily schedules evaluated against a world's game time.
 */
public class GameTimeDailyScheduleFactory extends GameTimeScheduleFactory<GameTimeDailySchedule> {

    /**
     * Format used to parse a daily game-time expression.
     */
    private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("HH:mm");

    /**
     * Creates a factory for daily game-time schedules.
     *
     * @param plugin BetonQuest plugin instance
     */
    public GameTimeDailyScheduleFactory(final Plugin plugin) {
        super(plugin);
    }

    @Override
    public GameTimeDailySchedule createNewInstance(final ScheduleIdentifier scheduleID, final SectionInstruction instruction) throws QuestException {
        final GameTimeScheduleData data = parseGameTimeData(instruction, false);
        final LocalTime timeToRun;
        try {
            timeToRun = LocalTime.parse(data.scheduleData().time(), TIME_FORMAT);
        } catch (final DateTimeParseException e) {
            throw new QuestException("Unable to parse game time '%s': %s".formatted(data.scheduleData().time(), e.getMessage()), e);
        }
        return new GameTimeDailySchedule(scheduleID, data.scheduleData().actions(), data.scheduleData().catchup(), data.config(), timeToRun);
    }
}
