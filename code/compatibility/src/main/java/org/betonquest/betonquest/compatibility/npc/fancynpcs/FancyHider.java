package org.betonquest.betonquest.compatibility.npc.fancynpcs;

import de.oliver.fancynpcs.api.events.NpcSpawnEvent;
import org.betonquest.betonquest.api.service.npc.NpcManager;
import org.betonquest.betonquest.kernel.scheduler.SchedulerProvider;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;

/**
 * Prevents respawning of hidden Npcs.
 */
public class FancyHider implements Listener {

    /**
     * The scheduler to pass to the Npc adapters.
     */
    private final SchedulerProvider schedulerProvider;

    /**
     * Manager to check current visibility.
     */
    private final NpcManager npcManager;

    /**
     * Create a new Fancy Hider to force Npc hiding.
     *
     * @param schedulerProvider the scheduler to run visibility updates with
     * @param npcManager        the npc manager to check if Npc is hidden
     */
    public FancyHider(final SchedulerProvider schedulerProvider, final NpcManager npcManager) {
        this.schedulerProvider = schedulerProvider;
        this.npcManager = npcManager;
    }

    /**
     * Cancels npc sending to player if the hide conditions are met.
     *
     * @param event the spawn event to listen
     */
    @EventHandler(priority = EventPriority.LOWEST, ignoreCancelled = true)
    public void onSpawn(final NpcSpawnEvent event) {
        if (npcManager.isHidden(new FancyAdapter(schedulerProvider, event.getNpc()), event.getPlayer())) {
            event.setCancelled(true);
        }
    }
}
