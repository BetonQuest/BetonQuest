package org.betonquest.betonquest.compatibility.effectlib;

import de.slikey.effectlib.EffectManager;
import de.slikey.effectlib.util.DynamicLocation;
import org.betonquest.betonquest.api.QuestException;
import org.betonquest.betonquest.api.identifier.NpcIdentifier;
import org.betonquest.betonquest.api.logger.BetonQuestLogger;
import org.betonquest.betonquest.api.profile.OnlineProfile;
import org.betonquest.betonquest.api.profile.ProfileProvider;
import org.betonquest.betonquest.api.quest.npc.Npc;
import org.betonquest.betonquest.api.scheduler.ScheduledTaskHandle;
import org.betonquest.betonquest.api.service.condition.ConditionManager;
import org.betonquest.betonquest.api.service.npc.NpcManager;
import org.betonquest.betonquest.kernel.scheduler.SchedulerProvider;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.Nullable;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;

/**
 * A {@link Runnable} that shows an EffectLib effect to all players that meet the required conditions.
 */
public class EffectLibRunnable implements Runnable {

    /**
     * Custom {@link BetonQuestLogger} instance for this class.
     */
    private final BetonQuestLogger log;

    /**
     * The profile provider instance.
     */
    private final ProfileProvider profileProvider;

    /**
     * Effect manager which will create and control the particles.
     */
    private final EffectManager manager;

    /**
     * The npc manager instance to retrieve NPCs.
     */
    private final NpcManager npcManager;

    /**
     * The condition manager instance handling conditions.
     */
    private final ConditionManager conditionManager;

    /**
     * The configuration of the effect to show.
     */
    private final EffectConfiguration effectConfiguration;

    /**
     * The condition check interval in ticks.
     */
    private final int conditionCheckInterval;

    /**
     * All player profiles that meet the conditions for this classes' effect.
     */
    private List<OnlineProfile> activeProfiles;

    /**
     * The last game tick the conditions were checked on.
     */
    private int lastConditionCheckTick;

    /**
     * Handle of the task showing this effect.
     */
    private ScheduledTaskHandle handle = ScheduledTaskHandle.noop();

    /**
     * Scheduler used to dispatch effect starts to the owning region.
     */
    @Nullable
    private SchedulerProvider schedulerProvider;

    /**
     * Constructs this runnable with the given effect.
     *
     * @param log                 the logger that will be used for logging
     * @param profileProvider     the profile provider instance
     * @param manager             the effect manager which will create and control the particles
     * @param effectConfiguration the effect to show
     * @param npcManager          the npc manager instance
     * @param conditionManager    the condition manager instance
     * @throws QuestException if the condition check interval could not be parsed
     */
    public EffectLibRunnable(final BetonQuestLogger log, final ProfileProvider profileProvider,
                             final EffectManager manager, final EffectConfiguration effectConfiguration,
                             final NpcManager npcManager, final ConditionManager conditionManager) throws QuestException {
        this.log = log;
        this.profileProvider = profileProvider;
        this.manager = manager;
        this.effectConfiguration = effectConfiguration;
        this.npcManager = npcManager;
        this.conditionManager = conditionManager;
        this.activeProfiles = new ArrayList<>();
        this.conditionCheckInterval = effectConfiguration.conditionCheckInterval().getValue(null).intValue();
    }

    /**
     * Starts showing this effect repeatedly.
     *
     * @param schedulerProvider the scheduler to run the effect on
     * @param delayTicks        the delay before the first run in ticks
     * @param periodTicks       the period between runs in ticks
     */
    public void start(final SchedulerProvider schedulerProvider, final long delayTicks, final long periodTicks) {
        this.schedulerProvider = schedulerProvider;
        handle = schedulerProvider.runTaskTimer(this, delayTicks, periodTicks);
    }

    /**
     * Stops showing this effect.
     */
    public void cancel() {
        handle.cancel();
    }

    @Override
    public void run() {
        final SchedulerProvider scheduler = schedulerProvider;
        if (scheduler == null) {
            return;
        }
        if (Bukkit.getCurrentTick() - lastConditionCheckTick >= conditionCheckInterval) {
            activeProfiles = checkActiveEffects();
            lastConditionCheckTick = Bukkit.getCurrentTick();
        }
        activateEffects(activeProfiles, scheduler);
    }

    private List<OnlineProfile> checkActiveEffects() {
        final List<OnlineProfile> activePlayerEffects = new ArrayList<>();
        for (final OnlineProfile onlineProfile : profileProvider.getOnlineProfiles()) {
            try {
                if (conditionManager.testAll(onlineProfile, effectConfiguration.conditions().getValue(onlineProfile))) {
                    activePlayerEffects.add(onlineProfile);
                }
            } catch (final QuestException e) {
                log.warn("Could not check conditions for effectlib effect '%s' for profile %s: %s".formatted(
                        effectConfiguration.settings().getName(), onlineProfile, e.getMessage()), e);
            }
        }
        return activePlayerEffects;
    }

    private void activateEffects(final List<OnlineProfile> activePlayers, final SchedulerProvider scheduler) {
        for (final OnlineProfile currentPlayer : activePlayers) {
            try {
                final String effectClass = effectConfiguration.effectClass().getValue(currentPlayer);
                runNPCEffects(effectClass, currentPlayer, scheduler);
                runLocationEffects(effectClass, currentPlayer, scheduler);
            } catch (final QuestException e) {
                log.warn("Could not resolve effectClass for effectlib effect '%s': %s".formatted(
                        effectConfiguration.settings().getName(), e.getMessage()), e);
            }
        }
    }

    private void runNPCEffects(final String effectClass, final OnlineProfile profile,
                               final SchedulerProvider scheduler) {
        final List<NpcIdentifier> identifiers;
        try {
            identifiers = effectConfiguration.npcs().getValue(profile);
        } catch (final QuestException e) {
            log.warn("Could not resolve npcs for effectlib effect '%s': %s".formatted(effectClass, e.getMessage()), e);
            return;
        }
        final Player player = profile.getPlayer();
        final List<Runnable> starts = new ArrayList<>();
        for (final NpcIdentifier npcId : identifiers) {
            if (npcManager.isHidden(npcId, profile)) {
                continue;
            }
            final Set<Npc<?>> npcs;
            try {
                npcs = npcManager.getAll(profile, npcId);
            } catch (final QuestException exception) {
                log.debug(npcId.getPackage(), "Could not get Npc for id '%s' in effects: %s".formatted(npcId, exception.getMessage()),
                        exception);
                continue;
            }
            collectNPCStarts(effectClass, player, npcId, npcs, starts);
        }
        if (starts.isEmpty()) {
            return;
        }
        final Runnable batch = () -> starts.forEach(Runnable::run);
        if (scheduler.isOwnedByCurrentRegion(player)) {
            batch.run();
        } else {
            scheduler.runTaskForEntity(player, batch);
        }
    }

    private void collectNPCStarts(final String effectClass, final Player player, final NpcIdentifier npcId,
                                  final Set<Npc<?>> npcs, final List<Runnable> starts) {
        for (final Npc<?> npc : npcs) {
            if (!npc.isSpawned()) {
                continue;
            }
            final Optional<Location> location = npc.getLocation();
            if (location.isEmpty()) {
                log.debug(npcId.getPackage(), "Spawned Npc '%s' has no location in effects.".formatted(npcId));
                continue;
            }

            if (!location.get().getWorld().equals(player.getWorld())) {
                continue;
            }

            starts.add(() -> manager.start(effectClass, effectConfiguration.settings(), new NpcDynamicLocation(npc),
                    new DynamicLocation(null, null), (ConfigurationSection) null, player));
        }
    }

    private void runLocationEffects(final String effectClass, final OnlineProfile profile,
                                    final SchedulerProvider scheduler) {
        try {
            final Player player = profile.getPlayer();
            for (final Location location : effectConfiguration.locations().getValue(profile)) {
                final Runnable start = () -> manager.start(effectClass, effectConfiguration.settings(),
                        location, player);
                if (scheduler.isOwnedByCurrentRegion(location)) {
                    start.run();
                } else {
                    scheduler.runTaskForLocation(location, start);
                }
            }
        } catch (final QuestException e) {
            log.warn("Could not resolve locations for effectlib effect '%s': %s".formatted(effectClass, e.getMessage()), e);
        }
    }

    /**
     * A dynamic location that has a Npc instead a Bukkit Entity.
     */
    private static final class NpcDynamicLocation extends DynamicLocation {

        /**
         * The Npc reference.
         */
        private final WeakReference<Npc<?>> npcWeakReference;

        /**
         * Create a new Dynamic Location with a Npc as "Entity".
         *
         * @param npc the npc to get the position
         */
        private NpcDynamicLocation(final Npc<?> npc) {
            super(npc.getEyeLocation().orElse(null));
            this.npcWeakReference = new WeakReference<>(npc);
        }

        @Override
        public void update() {
            final Npc<?> entityReference = npcWeakReference.get();
            if (entityReference == null) {
                return;
            }

            final Optional<Location> location = entityReference.getEyeLocation();
            if (location.isEmpty()) {
                return;
            }
            final Location currentLocation = location.get();
            setDirection(currentLocation.getDirection());
            updateFrom(currentLocation);
        }
    }
}
