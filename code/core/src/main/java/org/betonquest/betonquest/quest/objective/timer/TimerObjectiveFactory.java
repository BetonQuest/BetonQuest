package org.betonquest.betonquest.quest.objective.timer;

import org.betonquest.betonquest.api.QuestException;
import org.betonquest.betonquest.api.bukkit.event.PlayerObjectiveChangeEvent;
import org.betonquest.betonquest.api.identifier.ActionIdentifier;
import org.betonquest.betonquest.api.instruction.Argument;
import org.betonquest.betonquest.api.instruction.Instruction;
import org.betonquest.betonquest.api.quest.objective.Objective;
import org.betonquest.betonquest.api.quest.objective.ObjectiveFactory;
import org.betonquest.betonquest.api.quest.objective.service.ObjectiveService;
import org.betonquest.betonquest.api.service.action.ActionManager;
import org.betonquest.betonquest.kernel.scheduler.SchedulerProvider;

import java.util.Collections;
import java.util.List;

/**
 * Factory for creating {@link TimerObjective} instances from {@link Instruction}s.
 */
public class TimerObjectiveFactory implements ObjectiveFactory {

    /**
     * The action manager.
     */
    private final ActionManager actionManager;

    /**
     * The scheduler provider to schedule the timer with.
     */
    private final SchedulerProvider schedulerProvider;

    /**
     * Constructs a new TimerObjectiveFactory.
     *
     * @param actionManager     the action manager.
     * @param schedulerProvider the scheduler provider to schedule the timer with.
     */
    public TimerObjectiveFactory(final ActionManager actionManager, final SchedulerProvider schedulerProvider) {
        this.actionManager = actionManager;
        this.schedulerProvider = schedulerProvider;
    }

    @Override
    public Objective parseInstruction(final Instruction instruction, final ObjectiveService service) throws QuestException {
        final Argument<Number> targetAmount = instruction.number().get("amount", Integer.MAX_VALUE);
        final Argument<String> name = instruction.string().get("name", "");
        final Argument<Number> interval = instruction.number().get("interval", 1);
        final Argument<List<ActionIdentifier>> doneEvents = instruction.identifier(ActionIdentifier.class).list().get("done", Collections.emptyList());
        final TimerObjective objective = new TimerObjective(service, targetAmount, actionManager, schedulerProvider, name, interval, doneEvents);
        service.request(PlayerObjectiveChangeEvent.class).handler(objective::onPlayerObjectiveChange)
                .profile(PlayerObjectiveChangeEvent::getProfile).subscribe(false);
        return objective;
    }
}
