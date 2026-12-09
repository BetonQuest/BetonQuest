package org.betonquest.betonquest.conversation;

import org.betonquest.betonquest.api.profile.OnlineProfile;
import org.betonquest.betonquest.api.profile.Profile;
import org.betonquest.betonquest.api.profile.ProfileProvider;
import org.betonquest.betonquest.api.scheduler.ScheduledTaskHandle;
import org.betonquest.betonquest.kernel.scheduler.SchedulerProvider;
import org.betonquest.betonquest.lib.profile.ProfileKeyMap;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.PlayerDeathEvent;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Tags profiles that are in combat to prevent them from starting the conversation.
 */
public class CombatTagger implements Listener {

    /**
     * Contains a player profile if it is tagged as "in combat".
     * <p>
     * The scheduled task removes the entry from the same map after the delay.
     */
    private static Map<Profile, ScheduledTaskHandle> taggers = Map.of();

    /**
     * The profile provider instance.
     */
    private final ProfileProvider profileProvider;

    /**
     * Scheduler provider used to schedule the untagging task.
     */
    private final SchedulerProvider schedulerProvider;

    /**
     * Delay in seconds after a player profile is untagged from "in combat".
     */
    private final int delay;

    /**
     * Create the combat listener.
     *
     * @param profileProvider   the profile provider instance
     * @param schedulerProvider the scheduler provider to schedule the untagging task
     * @param delay             the delay in seconds after a player profile is untagged from "in combat"
     */
    @SuppressWarnings("PMD.AssignmentToNonFinalStatic")
    public CombatTagger(final ProfileProvider profileProvider, final SchedulerProvider schedulerProvider,
                        final int delay) {
        this.profileProvider = profileProvider;
        this.schedulerProvider = schedulerProvider;
        this.delay = delay;
        taggers = new ProfileKeyMap<>(profileProvider);
    }

    /**
     * Checks if the profile is combat-tagged.
     *
     * @param profile the {@link Profile} to check
     * @return true if the profile is tagged, false otherwise
     */
    public static boolean isTagged(final Profile profile) {
        return taggers.containsKey(profile);
    }

    /**
     * Tags a player as "in combat" if dealing or taking damage to or from an entity.
     *
     * @param event the event to listen
     */
    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onDamage(final EntityDamageByEntityEvent event) {
        final List<Profile> profiles = new ArrayList<>();
        if (event.getEntity() instanceof Player) {
            profiles.add(profileProvider.getProfile((Player) event.getEntity()));
        }
        if (event.getDamager() instanceof Player) {
            profiles.add(profileProvider.getProfile((Player) event.getDamager()));
        }
        for (final Profile profile : profiles) {
            final ScheduledTaskHandle running = taggers.get(profile);
            if (running != null) {
                running.cancel();
            }
            final ScheduledTaskHandle handle = schedulerProvider.runTaskLater(() -> taggers.remove(profile),
                    delay * 20L);
            taggers.put(profile, handle);
        }
    }

    /**
     * Removes the "in combat" tag.
     *
     * @param event the event to listen
     */
    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onDeath(final PlayerDeathEvent event) {
        final OnlineProfile onlineProfile = profileProvider.getProfile(event.getEntity());
        final ScheduledTaskHandle running = taggers.remove(onlineProfile);
        if (running != null) {
            running.cancel();
        }
    }
}
