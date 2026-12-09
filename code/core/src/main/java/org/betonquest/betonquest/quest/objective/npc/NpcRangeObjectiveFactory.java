package org.betonquest.betonquest.quest.objective.npc;

import org.betonquest.betonquest.api.QuestException;
import org.betonquest.betonquest.api.identifier.NpcIdentifier;
import org.betonquest.betonquest.api.instruction.Argument;
import org.betonquest.betonquest.api.instruction.Instruction;
import org.betonquest.betonquest.api.quest.objective.Objective;
import org.betonquest.betonquest.api.quest.objective.ObjectiveFactory;
import org.betonquest.betonquest.api.quest.objective.service.ObjectiveService;
import org.betonquest.betonquest.api.service.npc.NpcManager;
import org.betonquest.betonquest.kernel.scheduler.SchedulerProvider;

import java.util.List;

/**
 * Factory for creating {@link NpcRangeObjective} instances from {@link Instruction}s.
 */
public class NpcRangeObjectiveFactory implements ObjectiveFactory {

    /**
     * The npc manager to use.
     */
    private final NpcManager npcManager;

    /**
     * The scheduler provider to schedule the range check with.
     */
    private final SchedulerProvider schedulerProvider;

    /**
     * Creates a new instance of the NpcRangeObjectiveFactory.
     *
     * @param npcManager        the npc manager to use
     * @param schedulerProvider the scheduler provider to schedule the range check with
     */
    public NpcRangeObjectiveFactory(final NpcManager npcManager, final SchedulerProvider schedulerProvider) {
        this.npcManager = npcManager;
        this.schedulerProvider = schedulerProvider;
    }

    @Override
    public Objective parseInstruction(final Instruction instruction, final ObjectiveService service) throws QuestException {
        final Argument<List<NpcIdentifier>> npcIds = instruction.identifier(NpcIdentifier.class).list().get();
        final Argument<Trigger> trigger = instruction.enumeration(Trigger.class).get();
        final Argument<Number> radius = instruction.number().get();
        return new NpcRangeObjective(service, npcManager, schedulerProvider, npcIds, radius, trigger);
    }
}
