package org.betonquest.betonquest.api.schedule;

import org.betonquest.betonquest.api.QuestException;
import org.betonquest.betonquest.api.identifier.ScheduleIdentifier;
import org.betonquest.betonquest.api.instruction.section.SectionInstruction;

/**
 * Creates schedules from quest package configuration.
 *
 * @param <S> the schedule type
 * @since 3.4.0
 */
@FunctionalInterface
public interface ScheduleFactory<S extends Schedule> {

    /**
     * Creates a schedule from its configuration section.
     *
     * @param scheduleID  the identifier of the schedule
     * @param instruction the configuration section
     * @return the created schedule
     * @throws QuestException if the configuration is invalid
     * @since 3.4.0
     */
    S createNewInstance(ScheduleIdentifier scheduleID, SectionInstruction instruction) throws QuestException;
}
