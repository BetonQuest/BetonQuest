package org.betonquest.betonquest.compatibility.npc.fancynpcs;

import de.oliver.fancynpcs.api.Npc;
import org.betonquest.betonquest.api.profile.OnlineProfile;
import org.betonquest.betonquest.kernel.scheduler.SchedulerProvider;
import org.bukkit.Location;
import org.bukkit.entity.Player;

import java.util.Optional;

/**
 * FancyNpcs Compatibility Adapter for general BetonQuest NPC behaviour.
 */
public class FancyAdapter implements org.betonquest.betonquest.api.quest.npc.Npc<Npc> {

    /**
     * The scheduler to run visibility updates on.
     */
    private final SchedulerProvider schedulerProvider;

    /**
     * The FancyNpcs NPC instance.
     */
    private final Npc npc;

    /**
     * Create a new FancyNpcs NPC Adapter.
     *
     * @param schedulerProvider the scheduler to run visibility updates with
     * @param npc               the FancyNpcs NPC instance
     */
    public FancyAdapter(final SchedulerProvider schedulerProvider, final Npc npc) {
        this.schedulerProvider = schedulerProvider;
        this.npc = npc;
    }

    @Override
    public void teleport(final Location location) {
        npc.getData().setLocation(location);
        npc.moveForAll();
    }

    @Override
    public void spawn(final Location location) {
        if (!npc.getData().isSpawnEntity()) {
            npc.getData().setLocation(location);
            npc.spawnForAll();
        }
    }

    @Override
    public void despawn() {
        npc.removeForAll();
    }

    @Override
    public void show(final OnlineProfile onlineProfile) {
        schedulerProvider.runTaskAsync(() -> {
            final Player player = onlineProfile.getPlayer();
            final Boolean isVisible = npc.getIsVisibleForPlayer().get(player.getUniqueId());
            if (isVisible == null || !isVisible) {
                npc.spawn(player);
            }
        });
    }

    @Override
    public void hide(final OnlineProfile onlineProfile) {
        schedulerProvider.runTaskAsync(() -> {
            final Player player = onlineProfile.getPlayer();
            final Boolean isVisible = npc.getIsVisibleForPlayer().get(player.getUniqueId());
            if (isVisible == null || isVisible) {
                npc.remove(player);
            }
        });
    }

    @Override
    public Npc getOriginal() {
        return npc;
    }

    @Override
    public String getName() {
        return npc.getData().getName();
    }

    @Override
    public String getFormattedName() {
        return npc.getData().getDisplayName();
    }

    @Override
    public Optional<Location> getLocation() {
        return Optional.of(npc.getData().getLocation().clone());
    }

    @Override
    public Optional<Location> getEyeLocation() {
        return Optional.of(npc.getData().getLocation().clone().add(0, npc.getEyeHeight(), 0));
    }

    @Override
    public boolean isSpawned() {
        return npc.getData().isSpawnEntity();
    }
}
