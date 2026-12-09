package org.betonquest.betonquest.compatibility.npc.citizens;

import net.citizensnpcs.api.npc.NPC;
import net.citizensnpcs.api.npc.NPCRegistry;
import org.betonquest.betonquest.api.QuestException;
import org.betonquest.betonquest.api.instruction.Argument;
import org.betonquest.betonquest.api.instruction.Instruction;
import org.betonquest.betonquest.api.quest.npc.NpcFactory;
import org.betonquest.betonquest.api.quest.npc.NpcWrapper;
import org.betonquest.betonquest.kernel.scheduler.SchedulerProvider;

/**
 * Creates validated Npc Wrapper for Citizens Npcs.
 */
public class CitizensNpcFactory implements NpcFactory {

    /**
     * Source Registry of NPCs to use.
     */
    private final NPCRegistry registry;

    /**
     * Scheduler to teleport the NPCs with.
     */
    private final SchedulerProvider schedulerProvider;

    /**
     * Create a new Npc Factory with a specific registry.
     *
     * @param registry          the registry of NPCs to use
     * @param schedulerProvider the scheduler to teleport the NPCs with
     */
    public CitizensNpcFactory(final NPCRegistry registry, final SchedulerProvider schedulerProvider) {
        this.registry = registry;
        this.schedulerProvider = schedulerProvider;
    }

    @Override
    public NpcWrapper<NPC> parseInstruction(final Instruction instruction) throws QuestException {
        final boolean byName = instruction.bool().getFlag("byName", true)
                .getValue(null).orElse(false);
        if (byName) {
            return new CitizensNameWrapper(registry, schedulerProvider, instruction.string().get());
        }
        final Argument<Number> npcId = instruction.number().atLeast(0).get();
        return new CitizensWrapper(registry, schedulerProvider, npcId);
    }
}
