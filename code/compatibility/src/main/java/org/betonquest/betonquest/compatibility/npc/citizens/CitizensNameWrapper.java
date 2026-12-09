package org.betonquest.betonquest.compatibility.npc.citizens;

import net.citizensnpcs.api.npc.NPC;
import net.citizensnpcs.api.npc.NPCRegistry;
import org.betonquest.betonquest.api.QuestException;
import org.betonquest.betonquest.api.instruction.Argument;
import org.betonquest.betonquest.api.profile.Profile;
import org.betonquest.betonquest.api.quest.npc.Npc;
import org.betonquest.betonquest.api.quest.npc.NpcWrapper;
import org.betonquest.betonquest.kernel.scheduler.SchedulerProvider;
import org.jetbrains.annotations.Nullable;

import java.util.HashSet;
import java.util.Set;

/**
 * Citizens wrapper to get a Npc.
 */
public class CitizensNameWrapper implements NpcWrapper<NPC> {

    /**
     * Source Registry of NPCs to use.
     */
    private final NPCRegistry registry;

    /**
     * Scheduler to teleport the NPCs with.
     */
    private final SchedulerProvider schedulerProvider;

    /**
     * Name of the Npc.
     */
    private final Argument<String> npcName;

    /**
     * Create a new Citizens Npc Wrapper.
     *
     * @param registry          the registry of NPCs to use
     * @param schedulerProvider the scheduler to teleport the NPCs with
     * @param npcName           the name of the Npc
     */
    public CitizensNameWrapper(final NPCRegistry registry, final SchedulerProvider schedulerProvider,
                               final Argument<String> npcName) {
        this.registry = registry;
        this.schedulerProvider = schedulerProvider;
        this.npcName = npcName;
    }

    @Override
    public Npc<NPC> getNpc(@Nullable final Profile profile) throws QuestException {
        NPC selectedNpc = null;
        final String npcName = this.npcName.getValue(profile);
        for (final NPC npc : registry) {
            if (npc.getName().equals(npcName)) {
                if (selectedNpc == null) {
                    selectedNpc = npc;
                } else {
                    throw new QuestException("Multiple Citizens NPCs with the same name: '%s'".formatted(npcName));
                }
            }
        }
        if (selectedNpc == null) {
            throw new QuestException("Citizens NPC with name '%s' does not exist".formatted(npcName));
        }
        return new CitizensAdapter(selectedNpc, schedulerProvider);
    }

    @Override
    public Set<Npc<NPC>> getNpcs(@Nullable final Profile profile) throws QuestException {
        final Set<Npc<NPC>> npcs = new HashSet<>();
        final String npcName = this.npcName.getValue(profile);
        for (final NPC npc : registry) {
            if (npc.getName().equals(npcName)) {
                npcs.add(new CitizensAdapter(npc, schedulerProvider));
            }
        }
        if (npcs.isEmpty()) {
            throw new QuestException("Citizens NPC with name '%s' does not exist".formatted(npcName));
        }
        return npcs;
    }
}
