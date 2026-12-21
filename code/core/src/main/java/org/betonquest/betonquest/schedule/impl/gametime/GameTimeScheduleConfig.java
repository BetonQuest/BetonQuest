package org.betonquest.betonquest.schedule.impl.gametime;

import org.betonquest.betonquest.api.service.schedule.GameTimeService;
import org.bukkit.World;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.Set;

/**
 * World, source, calendar epoch, and excluded time-change causes for a game-time schedule.
 *
 * @param world  the schedule's world
 * @param source the registered time source
 * @param epoch  the calendar date associated with the source's epoch
 * @param skip   time-change causes excluded from catch-up
 */
public record GameTimeScheduleConfig(World world, String source, LocalDate epoch, Set<String> skip) {

    /**
     * Default calendar date for the first world-time day.
     */
    private static final LocalDate DEFAULT_EPOCH = LocalDate.of(0, 1, 1);

    /**
     * Gets the current time from the configured source and applies this schedule's epoch.
     *
     * @param gameTimeService service providing time sources
     * @return the schedule's current calendar time
     */
    public LocalDateTime currentTime(final GameTimeService gameTimeService) {
        return adjustTime(gameTimeService.getTime(source, world));
    }

    /**
     * Applies this schedule's epoch to a time from the configured source.
     *
     * @param time time from the source
     * @return the time in the schedule's calendar
     */
    public LocalDateTime adjustTime(final LocalDateTime time) {
        return time.plusDays(ChronoUnit.DAYS.between(DEFAULT_EPOCH, epoch));
    }
}
