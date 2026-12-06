package org.betonquest.betonquest.schedule.impl.interval;

import org.betonquest.betonquest.api.QuestException;
import org.betonquest.betonquest.api.identifier.ActionIdentifier;
import org.betonquest.betonquest.api.identifier.ScheduleIdentifier;
import org.betonquest.betonquest.api.instruction.section.SectionInstruction;
import org.betonquest.betonquest.api.schedule.CatchupStrategy;
import org.betonquest.betonquest.schedule.impl.gametime.GameTimeScheduleConfig;
import org.betonquest.betonquest.schedule.impl.gametime.GameTimeScheduleFactory;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.plugin.Plugin;

import java.time.Duration;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Creates fixed interval schedules.
 */
public class IntervalScheduleFactory extends GameTimeScheduleFactory<IntervalSchedule> {

    /**
     * Accepted interval value and unit syntax.
     */
    private static final Pattern INTERVAL_PATTERN = Pattern.compile("^(\\d+)(ms|s|m|h|d)$");

    /**
     * Creates an interval schedule factory.
     *
     * @param plugin BetonQuest plugin instance
     */
    public IntervalScheduleFactory(final Plugin plugin) {
        super(plugin);
    }

    @Override
    public IntervalSchedule createNewInstance(final ScheduleIdentifier scheduleID, final SectionInstruction instruction) throws QuestException {
        final ConfigurationSection section = instruction.getSection();
        final String rawInterval = section.getString("interval");
        if (rawInterval == null) {
            throw new QuestException("Missing interval instruction");
        }
        final Duration interval = parseInterval(rawInterval);
        final String source = section.getString("source", "realtime");
        final Optional<GameTimeScheduleConfig> gameTimeConfig = "realtime".equalsIgnoreCase(source)
                ? Optional.empty() : Optional.of(parseGameTimeConfig(instruction, source));
        final List<ActionIdentifier> actions = parseScheduleActions(instruction);
        return new IntervalSchedule(scheduleID, actions, CatchupStrategy.NONE, interval,
                section.getBoolean("immediate", false), gameTimeConfig.orElse(null));
    }

    private Duration parseInterval(final String rawInterval) throws QuestException {
        final Matcher matcher = INTERVAL_PATTERN.matcher(rawInterval.trim().toLowerCase(Locale.ROOT));
        if (!matcher.matches()) {
            throw new QuestException("Invalid interval '%s'; use a positive duration such as 250ms or 2s".formatted(rawInterval));
        }
        final Duration duration;
        final long intervalMillis;
        try {
            duration = durationFor(Long.parseLong(matcher.group(1)), matcher.group(2));
            intervalMillis = duration.toMillis();
        } catch (final ArithmeticException | NumberFormatException e) {
            throw new QuestException("Interval '%s' is too large".formatted(rawInterval), e);
        }
        if (duration.isZero() || duration.isNegative() || intervalMillis == 0) {
            throw new QuestException("Interval must be at least one millisecond");
        }
        return duration;
    }

    private Duration durationFor(final long amount, final String unit) {
        return switch (unit) {
            case "ms" -> Duration.ofMillis(amount);
            case "s" -> Duration.ofSeconds(amount);
            case "m" -> Duration.ofMinutes(amount);
            case "h" -> Duration.ofHours(amount);
            case "d" -> Duration.ofDays(amount);
            default -> throw new IllegalStateException("Unsupported interval unit");
        };
    }
}
