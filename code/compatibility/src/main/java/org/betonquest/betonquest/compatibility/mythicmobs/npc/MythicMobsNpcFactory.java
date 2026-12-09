package org.betonquest.betonquest.compatibility.mythicmobs.npc;

import io.lumine.mythic.core.mobs.ActiveMob;
import io.lumine.mythic.core.mobs.MobExecutor;
import org.betonquest.betonquest.api.QuestException;
import org.betonquest.betonquest.api.instruction.Instruction;
import org.betonquest.betonquest.api.quest.npc.NpcFactory;
import org.betonquest.betonquest.api.quest.npc.NpcWrapper;
import org.betonquest.betonquest.compatibility.mythicmobs.MythicHider;
import org.betonquest.betonquest.compatibility.mythicmobs.npc.type.Type;
import org.betonquest.betonquest.kernel.scheduler.SchedulerProvider;

/**
 * Creates validated Npc Wrapper for MythicMobs Npcs.
 */
public class MythicMobsNpcFactory implements NpcFactory {

    /**
     * Instance to get mobs from the MythicMobs plugin.
     */
    private final MobExecutor mobExecutor;

    /**
     * Hider for Mobs.
     */
    private final MythicHider mythicHider;

    /**
     * Scheduler to teleport spawned mobs with.
     */
    private final SchedulerProvider schedulerProvider;

    /**
     * If the factory attempted to create an instance.
     */
    private boolean created;

    /**
     * Creates a new factory to get MythicMobs as Npcs from Instructions.
     *
     * @param mobExecutor       to get mobs from the MythicMobs plugin
     * @param mythicHider       the hider for mobs
     * @param schedulerProvider the scheduler to teleport spawned mobs with
     */
    public MythicMobsNpcFactory(final MobExecutor mobExecutor, final MythicHider mythicHider,
                                final SchedulerProvider schedulerProvider) {
        this.mobExecutor = mobExecutor;
        this.mythicHider = mythicHider;
        this.schedulerProvider = schedulerProvider;
    }

    @Override
    public NpcWrapper<ActiveMob> parseInstruction(final Instruction instruction) throws QuestException {
        created = true;
        final Type type = instruction.enumeration(Type.class).get().getValue(null);
        return type.parse(instruction, mythicHider, mobExecutor, schedulerProvider);
    }

    /**
     * Gets if the factory created an identifier and resets the state information.
     *
     * @return true if the factory was used since the last call of this method
     */
    public boolean createdAnIdentifier() {
        final boolean tmp = created;
        created = false;
        return tmp;
    }
}
