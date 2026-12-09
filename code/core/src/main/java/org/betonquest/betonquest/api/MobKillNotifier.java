package org.betonquest.betonquest.api;

import org.betonquest.betonquest.api.bukkit.event.ProfileEvent;
import org.betonquest.betonquest.api.profile.Profile;
import org.betonquest.betonquest.kernel.scheduler.SchedulerProvider;
import org.bukkit.entity.Entity;
import org.bukkit.event.HandlerList;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Notifies the MobKillObjective about the mob being killed. If your plugin
 * allows players to kill mobs without direct contact (like spells), call
 * addKill method each time the player kills a mob like that.
 */
public final class MobKillNotifier {

    /**
     * A list of all handlers for this event.
     */
    private static final HandlerList HANDLER_LIST = new HandlerList();

    /**
     * The static Notifier instance.
     */
    @Nullable
    private static MobKillNotifier instance;

    /**
     * The scheduler provider used to schedule the cleanup task.
     */
    @Nullable
    private static SchedulerProvider schedulerProvider;

    /**
     * The scheduler provider of this notifier.
     */
    private final SchedulerProvider provider;

    /**
     * Already counted entities.
     */
    private final List<UUID> entities = new ArrayList<>();

    private MobKillNotifier(final SchedulerProvider provider) {
        this.provider = provider;
        provider.runTaskTimer(entities::clear, 1, 1);
    }

    /**
     * Sets the scheduler provider used to schedule the cleanup task.
     *
     * @param provider the scheduler provider
     */
    public static void setSchedulerProvider(final SchedulerProvider provider) {
        schedulerProvider = provider;
    }

    /**
     * Call this method when you detect that a player killed a mob in a
     * non-standard way (i.e. a spell, projectile weapon etc.)
     *
     * @param killer the {@link Profile} that killed the mob
     * @param killed the mob that was killed
     */
    @SuppressWarnings("PMD.AvoidSynchronizedStatement")
    public static void addKill(final Profile killer, final Entity killed) {
        final MobKillNotifier notifier;
        synchronized (MobKillNotifier.class) {
            if (instance == null) {
                final SchedulerProvider provider = schedulerProvider;
                if (provider == null) {
                    throw new IllegalStateException("MobKillNotifier is not initialized with a scheduler provider");
                }
                instance = new MobKillNotifier(provider);
            }
            if (instance.entities.contains(killed.getUniqueId())) {
                return;
            }
            instance.entities.add(killed.getUniqueId());
            notifier = instance;
        }
        new MobKilledEvent(killer, !notifier.provider.isPrimaryThread(), killed).callEvent();
    }

    /**
     * Is fired when BetonQuests receives info about a new, unique mob kill.
     */
    public static class MobKilledEvent extends ProfileEvent {

        /**
         * Killed entity.
         */
        private final Entity killed;

        /**
         * Create a new Mob killed event.
         *
         * @param killer  the profile to progress
         * @param isAsync whether the event is async
         * @param killed  the entity to count as progress
         */
        public MobKilledEvent(final Profile killer, final boolean isAsync, final Entity killed) {
            super(killer, isAsync);
            this.killed = killed;
        }

        /**
         * Get the HandlerList of this event.
         *
         * @return the HandlerList.
         */
        public static HandlerList getHandlerList() {
            return HANDLER_LIST;
        }

        /**
         * Get the entity that was killed.
         *
         * @return the entity that was killed
         */
        public Entity getEntity() {
            return killed;
        }

        @Override
        public HandlerList getHandlers() {
            return HANDLER_LIST;
        }
    }
}
