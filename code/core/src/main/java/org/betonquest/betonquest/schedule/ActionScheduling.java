package org.betonquest.betonquest.schedule;

import org.betonquest.betonquest.api.QuestException;
import org.betonquest.betonquest.api.identifier.IdentifierFactory;
import org.betonquest.betonquest.api.identifier.ScheduleIdentifier;
import org.betonquest.betonquest.api.instruction.section.SectionInstruction;
import org.betonquest.betonquest.api.logger.BetonQuestLogger;
import org.betonquest.betonquest.api.schedule.Schedule;
import org.betonquest.betonquest.api.schedule.ScheduleRegistry;
import org.betonquest.betonquest.api.schedule.ScheduleType;
import org.betonquest.betonquest.api.service.instruction.Instructions;
import org.betonquest.betonquest.kernel.processor.PostLoadTask;
import org.betonquest.betonquest.kernel.processor.SectionProcessor;

import java.util.Map;

/**
 * Class responsible for managing schedule types, their schedulers, as well as parsing schedules from config.
 */
public class ActionScheduling extends SectionProcessor<ScheduleIdentifier, Schedule> implements PostLoadTask {

    /**
     * Map that contains all types of schedulers,
     * with keys being their names and values holding the scheduler and schedule class.
     */
    private final ScheduleRegistry scheduleTypes;

    /**
     * Service for the current time of each loaded world.
     */
    private final GameTimeServiceImpl gameTimeService;

    /**
     * Creates a new instance of the action scheduling class.
     *
     * @param log               the logger that will be used for logging
     * @param instructionApi    the instruction api to use
     * @param scheduleRegistry  map containing the schedule types, provided by {@link org.betonquest.betonquest.BetonQuest}
     * @param identifierFactory the identifier factory to create {@link ScheduleIdentifier}s for this type
     * @param gameTimeService service used to poll world time and time changes
     */
    public ActionScheduling(final BetonQuestLogger log, final Instructions instructionApi,
                            final ScheduleRegistry scheduleRegistry, final IdentifierFactory<ScheduleIdentifier> identifierFactory,
                            final GameTimeServiceImpl gameTimeService) {
        super(log, instructionApi, identifierFactory, "Schedule", "schedules");
        this.scheduleTypes = scheduleRegistry;
        this.gameTimeService = gameTimeService;
    }

    @Override
    protected Map.Entry<ScheduleIdentifier, Schedule> loadSection(final String sectionName, final SectionInstruction instruction) throws QuestException {
        final ScheduleIdentifier scheduleID = getIdentifier(instruction.getPackage(), sectionName);
        log.debug(instruction.getPackage(), "Parse schedule '%s'...".formatted(scheduleID));
        final ScheduleType<?, ?> scheduleType = instruction.read().value("type").parse(scheduleTypes::getFactory).get().getValue(null);
        final Schedule scheduleInstance = createAndScheduleNewInstance(scheduleID, instruction, scheduleType);
        return Map.entry(scheduleID, scheduleInstance);
    }

    private <S extends Schedule, T> S createAndScheduleNewInstance(final ScheduleIdentifier scheduleID,
                                                                   final SectionInstruction instruction,
                                                                   final ScheduleType<S, T> scheduleType) throws QuestException {
        final S schedule = scheduleType.scheduleFactory().createNewInstance(scheduleID, instruction);
        scheduleType.scheduler().addSchedule(schedule);
        return schedule;
    }

    /**
     * Start all schedulers and activate all schedules.
     */
    @SuppressWarnings("PMD.AvoidCatchingGenericException")
    @Override
    public void startAll() {
        log.debug("Starting schedulers...");
        gameTimeService.start();
        for (final ScheduleType<?, ?> type : scheduleTypes.getRegisteredTypes()) {
            try {
                type.scheduler().start();
            } catch (final Exception e) {
                log.error("Error while enabling '%s': %s".formatted(type.scheduler(), e.getMessage()), e);
            }
        }
    }

    @SuppressWarnings("PMD.AvoidCatchingGenericException")
    @Override
    public void clear() {
        log.debug("Stopping schedulers...");
        for (final ScheduleType<?, ?> type : scheduleTypes.getRegisteredTypes()) {
            try {
                type.scheduler().stop();
            } catch (final Exception e) {
                log.error("Error while stopping '%s': %s".formatted(type.scheduler(), e.getMessage()), e);
            }
        }
        gameTimeService.stop();
        super.clear();
    }
}
