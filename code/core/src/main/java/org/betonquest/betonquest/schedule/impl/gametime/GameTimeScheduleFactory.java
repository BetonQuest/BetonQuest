package org.betonquest.betonquest.schedule.impl.gametime;

import org.betonquest.betonquest.api.QuestException;
import org.betonquest.betonquest.api.instruction.section.SectionInstruction;
import org.betonquest.betonquest.api.schedule.Schedule;
import org.betonquest.betonquest.schedule.impl.BaseScheduleFactory;
import org.bukkit.World;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.plugin.Plugin;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Parses the common world and calendar options for game-time schedules.
 *
 * @param <S> the game-time schedule type
 */
public abstract class GameTimeScheduleFactory<S extends Schedule> extends BaseScheduleFactory<S> {

    /**
     * Default world-time source.
     */
    private static final String DEFAULT_TIME_SOURCE = "minecraft";

    /**
     * Default calendar date for the first day of a world.
     */
    private static final String DEFAULT_EPOCH = "0000-01-01";

    /**
     * Plugin used to resolve configured worlds.
     */
    private final Plugin plugin;

    /**
     * Creates a game-time schedule factory.
     *
     * @param plugin BetonQuest plugin instance
     */
    protected GameTimeScheduleFactory(final Plugin plugin) {
        super();
        this.plugin = plugin;
    }

    /**
     * Parses the common fields and default source from a game-time schedule.
     *
     * @param instruction configuration section to parse
     * @return the common fields and game-time configuration
     * @throws QuestException if a required option cannot be parsed
     */
    protected GameTimeScheduleData parseGameTimeData(final SectionInstruction instruction) throws QuestException {
        final String source = instruction.getSection().getString("source", DEFAULT_TIME_SOURCE);
        return new GameTimeScheduleData(parseScheduleData(instruction), parseGameTimeConfig(instruction, source));
    }

    /**
     * Parses world, epoch, and skip options for a game-time source.
     *
     * @param instruction configuration section to parse
     * @param source      game-time source name
     * @return parsed game-time configuration
     * @throws QuestException if the world or epoch is invalid
     */
    protected GameTimeScheduleConfig parseGameTimeConfig(final SectionInstruction instruction, final String sourceOverride)
            throws QuestException {
        final ConfigurationSection section = instruction.getSection();
        final String worldName = section.getString("world");
        if (worldName == null) {
            throw new QuestException("Missing required world for game-time schedule");
        }
        final World world = plugin.getServer().getWorld(worldName);
        if (world == null) {
            throw new QuestException("Unknown world '%s' for game-time schedule".formatted(worldName));
        }
        final String rawEpoch = section.getString("epoch", DEFAULT_EPOCH);
        final LocalDate epoch;
        try {
            epoch = LocalDate.parse(rawEpoch);
        } catch (final DateTimeParseException e) {
            throw new QuestException("Invalid game-time epoch '%s'".formatted(rawEpoch), e);
        }
        final List<String> skipList = instruction.read().value("skip").string().list().getOptional(List.of()).getValue(null);
        final Set<String> skip = skipList.stream().map(value -> value.toLowerCase(Locale.ROOT)).collect(Collectors.toUnmodifiableSet());
        return new GameTimeScheduleConfig(world, sourceOverride, epoch, skip);
    }

    /**
     * Parses common fields for a schedule using a selected game-time source.
     *
     * @param instruction configuration section to parse
     * @param source      game-time source name
     * @return the common fields and game-time configuration
     * @throws QuestException if a required option cannot be parsed
     */
    protected GameTimeScheduleData parseGameTimeData(final SectionInstruction instruction, final String source) throws QuestException {
        return new GameTimeScheduleData(parseScheduleData(instruction), parseGameTimeConfig(instruction, source));
    }

    protected record GameTimeScheduleData(ScheduleData scheduleData, GameTimeScheduleConfig config) {

    }
}
