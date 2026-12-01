package org.betonquest.betonquest.compatibility.npc.citizens;

import net.citizensnpcs.api.event.SpawnReason;
import net.citizensnpcs.api.npc.NPC;
import net.citizensnpcs.api.trait.trait.PlayerFilter;
import org.betonquest.betonquest.api.profile.OnlineProfile;
import org.betonquest.betonquest.api.quest.npc.Npc;
import org.betonquest.betonquest.util.scheduler.SchedulerProvider;
import org.bukkit.Location;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.event.player.PlayerTeleportEvent;

import java.util.Optional;

/**
 * Citizens Compatibility Adapter for BetonQuest Npcs.
 */
public class CitizensAdapter implements Npc<NPC> {

    /**
     * The Citizens NPC instance.
     */
    private final NPC npc;

    /**
     * Scheduler to teleport the NPCs with.
     */
    private final SchedulerProvider schedulerProvider;

    /**
     * Create a new Citizens Npc Adapter.
     *
     * @param npc               the Citizens NPC instance
     * @param schedulerProvider the scheduler to teleport the NPCs with
     */
    public CitizensAdapter(final NPC npc, final SchedulerProvider schedulerProvider) {
        this.npc = npc;
        this.schedulerProvider = schedulerProvider;
    }

    @Override
    public NPC getOriginal() {
        return npc;
    }

    @Override
    public String getName() {
        return npc.getName();
    }

    @Override
    public String getFormattedName() {
        return npc.getFullName();
    }

    @Override
    public Optional<Location> getLocation() {
        final Entity entity = npc.getEntity();
        if (entity == null) {
            return Optional.ofNullable(npc.getStoredLocation());
        }
        return Optional.of(entity.getLocation());
    }

    @Override
    public Optional<Location> getEyeLocation() {
        final Entity entity = npc.getEntity();
        if (entity instanceof LivingEntity) {
            return Optional.of(((LivingEntity) entity).getEyeLocation());
        }
        return getLocation();
    }

    @Override
    public void teleport(final Location location) {
        CitizensIntegrator.getCitizensMoveInstance().stopNPCMoving(npc);
        npc.getNavigator().cancelNavigation();
        if (npc.isSpawned()) {
            schedulerProvider.teleportAsync(npc.getEntity(), location, PlayerTeleportEvent.TeleportCause.PLUGIN);
        }
    }

    @Override
    public boolean isSpawned() {
        return npc.isSpawned();
    }

    @Override
    public void spawn(final Location location) {
        if (!npc.isSpawned()) {
            npc.spawn(location, SpawnReason.PLUGIN);
        }
    }

    @Override
    public void despawn() {
        if (npc.isSpawned()) {
            npc.despawn();
        }
    }

    @Override
    public void show(final OnlineProfile onlineProfile) {
        final PlayerFilter filter = npc.getOrAddTrait(PlayerFilter.class);
        if (filter.isAllowlist()) {
            filter.addPlayer(onlineProfile.getPlayerUUID());
        } else {
            filter.removePlayer(onlineProfile.getPlayerUUID());
        }
    }

    @Override
    public void hide(final OnlineProfile onlineProfile) {
        final PlayerFilter filter = npc.getOrAddTrait(PlayerFilter.class);
        if (filter.isDenylist()) {
            filter.addPlayer(onlineProfile.getPlayerUUID());
        } else {
            filter.removePlayer(onlineProfile.getPlayerUUID());
        }
    }
}
