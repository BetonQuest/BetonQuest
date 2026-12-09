package org.betonquest.betonquest.compatibility.holograms;

import org.betonquest.betonquest.api.profile.OnlineProfile;
import org.betonquest.betonquest.api.scheduler.ScheduledTaskHandle;
import org.betonquest.betonquest.kernel.scheduler.SchedulerProvider;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Groups all holograms with same update interval and updates them with a single scheduled task.
 */
@SuppressWarnings("PMD.TooManyMethods")
public final class HologramRunner {

    /**
     * Static HashMap of all active runners. The key is the interval of the runner, the value is the runner itself.
     */
    private static final Map<Integer, HologramRunner> RUNNERS = new HashMap<>();

    /**
     * ArrayList of all holograms of a single runner.
     */
    private final List<HologramWrapper> holograms = new ArrayList<>();

    /**
     * Times the periodic execution of content and visibility refresh.
     */
    @Nullable
    private ScheduledTaskHandle task;

    /**
     * The empty default constructor.
     */
    private HologramRunner() {
    }

    /**
     * Adds a new HologramWrapper to the execution cycle. Decides whether to create a new runner or add the
     * Hologram to an existing runner that shares the same cycle in ticks.
     *
     * @param hologram Hologram to be added.
     */
    /* default */
    static void addHologram(final HologramWrapper hologram) {
        RUNNERS.computeIfAbsent(hologram.interval(), k -> new HologramRunner())
                .addRunnerHologram(hologram);
    }

    /**
     * Creates the run task instances of the HologramRunners.
     *
     * @param schedulerProvider the scheduler provider to start tasks
     */
    /* default */
    static void start(final SchedulerProvider schedulerProvider) {
        for (final Map.Entry<Integer, HologramRunner> entry : RUNNERS.entrySet()) {
            final HologramRunner runner = entry.getValue();
            final int updateInterval = entry.getKey();
            if (updateInterval > 0) {
                runner.task = schedulerProvider.runTaskTimer(
                        () -> runner.scheduleUpdates(schedulerProvider), 0, updateInterval);
            }
            for (final HologramWrapper hologram : runner.holograms) {
                hologram.initialiseContent();
                hologram.holograms().forEach(BetonHologram::showAll);
                hologram.updateVisibility();
            }
        }
    }

    /**
     * Schedules the content and visibility refresh of all holograms of this runner.
     * <p>
     * Content updates run on the scheduler owning the hologram location and player visibility runs on the
     * scheduler owning the player entity, because both touch region-bound state on Folia. A single global
     * timer only dispatches and must not mutate the holograms itself.
     *
     * @param schedulerProvider the scheduler provider to dispatch the updates
     */
    private void scheduleUpdates(final SchedulerProvider schedulerProvider) {
        for (final HologramWrapper hologramWrapper : holograms) {
            updateVisibility(hologramWrapper, schedulerProvider);
            for (final BetonHologram hologram : hologramWrapper.holograms()) {
                schedulerProvider.runTaskForLocation(hologram.getLocation(),
                        () -> hologramWrapper.updateContent(hologram));
            }
        }
    }

    /**
     * Schedules a visibility refresh for a single hologram wrapper.
     * <p>
     * Holograms without conditions and range are shown globally on their own location scheduler, all other
     * holograms are updated per online player on the scheduler owning that player entity.
     *
     * @param hologramWrapper   the hologram wrapper to refresh
     * @param schedulerProvider the scheduler provider to dispatch the updates
     */
    /* default */
    static void updateVisibility(final HologramWrapper hologramWrapper, final SchedulerProvider schedulerProvider) {
        if (hologramWrapper.isUnconditionallyVisible()) {
            for (final BetonHologram hologram : hologramWrapper.holograms()) {
                schedulerProvider.runTaskForLocation(hologram.getLocation(), hologram::showAll);
            }
            return;
        }
        for (final OnlineProfile onlineProfile : hologramWrapper.profileProvider().getOnlineProfiles()) {
            schedulerProvider.runTaskForEntity(onlineProfile.getPlayer(),
                    () -> hologramWrapper.updateVisibilityForPlayer(onlineProfile));
        }
    }

    /**
     * Refreshes all HologramRunners for a single player.
     *
     * @param profile The online player's profile.
     */
    public static void refresh(final OnlineProfile profile) {
        for (final HologramRunner hologramRunner : RUNNERS.values()) {
            hologramRunner.refreshRunner(profile);
        }
    }

    /**
     * Updates all HologramRunners' holograms' contents.
     */
    public static void updateAllContents() {
        for (final HologramRunner hologramRunner : RUNNERS.values()) {
            for (final HologramWrapper wrapper : hologramRunner.holograms) {
                wrapper.updateContent();
            }
        }
    }

    /**
     * Hides all holograms for the given player.
     *
     * @param player the player to hide all holograms  for
     */
    public static void remove(final Player player) {
        for (final HologramRunner hologramRunner : RUNNERS.values()) {
            for (final HologramWrapper wrapper : hologramRunner.holograms) {
                for (final BetonHologram hologram : wrapper.holograms()) {
                    hologram.hide(player);
                }
            }
        }
    }

    /**
     * Cancels hologram updating loop and removes all BetonQuest-registered holograms.
     */
    public static void cancel() {
        for (final HologramRunner hologramRunner : RUNNERS.values()) {
            hologramRunner.cancelRunner();
        }
        RUNNERS.clear();
    }

    /**
     * Adds a new hologram to the runner.
     *
     * @param hologramWrapper The hologram to add.
     */
    private void addRunnerHologram(final HologramWrapper hologramWrapper) {
        holograms.add(hologramWrapper);
    }

    /**
     * Refreshes all HologramRunners for a single player.
     *
     * @param profile The online player's profile.
     */
    private void refreshRunner(final OnlineProfile profile) {
        for (final HologramWrapper wrapper : holograms) {
            wrapper.updateVisibilityForPlayer(profile);
        }
    }

    private void cancelRunner() {
        if (task != null) {
            task.cancel();
            task = null;
        }
        for (final HologramWrapper hologramWrapper : holograms) {
            for (final BetonHologram betonHologram : hologramWrapper.holograms()) {
                betonHologram.hideAll();
                betonHologram.delete();
            }
            hologramWrapper.holograms().clear();
        }
        holograms.clear();
    }
}
