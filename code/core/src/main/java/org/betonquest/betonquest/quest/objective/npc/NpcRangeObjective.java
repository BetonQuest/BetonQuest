package org.betonquest.betonquest.quest.objective.npc;

import org.betonquest.betonquest.api.DefaultObjective;
import org.betonquest.betonquest.api.QuestException;
import org.betonquest.betonquest.api.QuestListException;
import org.betonquest.betonquest.api.common.function.QuestBiPredicate;
import org.betonquest.betonquest.api.identifier.NpcIdentifier;
import org.betonquest.betonquest.api.instruction.Argument;
import org.betonquest.betonquest.api.profile.OnlineProfile;
import org.betonquest.betonquest.api.profile.Profile;
import org.betonquest.betonquest.api.quest.npc.Npc;
import org.betonquest.betonquest.api.quest.objective.service.ObjectiveService;
import org.betonquest.betonquest.api.scheduler.ScheduledTaskHandle;
import org.betonquest.betonquest.api.service.npc.NpcManager;
import org.betonquest.betonquest.lib.profile.ProfileKeyMap;
import org.betonquest.betonquest.kernel.scheduler.SchedulerProvider;
import org.bukkit.Location;
import org.bukkit.entity.Player;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * The player has to reach a certain radius around a specified Npc.
 */
public class NpcRangeObjective extends DefaultObjective {

    /**
     * The npc manager to use.
     */
    private final NpcManager npcManager;

    /**
     * Stores the relevant Npc Ids to get their locations.
     */
    private final Argument<List<NpcIdentifier>> npcIds;

    /**
     * Maximal distance between player and NPC.
     */
    private final Argument<Number> radius;

    /**
     * Checks if the condition based on the {@link Trigger} is not met.
     */
    private final QuestBiPredicate<Profile, Boolean> checkStuff;

    /**
     * Stores the state of the profile to ensure correct completion based on the {@link Trigger}.
     */
    private final Map<Profile, Boolean> playersInRange;

    /**
     * Handle to stop the range check loop.
     */
    private final ScheduledTaskHandle npcMoveTask;

    /**
     * The scheduler provider used to run profile checks on the owning region.
     */
    private final SchedulerProvider schedulerProvider;

    /**
     * Creates a new NPCRangeObjective from the given instruction.
     *
     * @param service           the objective service
     * @param npcManager        the npc manager to use
     * @param schedulerProvider the scheduler provider to schedule the range check with
     * @param npcIds            the list of Npc IDs to check
     * @param radius            the radius around the Npc
     * @param trigger           the trigger type for the objective
     */
    public NpcRangeObjective(final ObjectiveService service, final NpcManager npcManager, final SchedulerProvider schedulerProvider,
                             final Argument<List<NpcIdentifier>> npcIds, final Argument<Number> radius, final Argument<Trigger> trigger) {
        super(service);
        this.schedulerProvider = schedulerProvider;
        this.npcManager = npcManager;
        this.npcIds = npcIds;
        this.radius = radius;
        this.checkStuff = getStuff(trigger);
        this.playersInRange = new ProfileKeyMap<>(service.getProfileProvider(), new ConcurrentHashMap<>());
        this.npcMoveTask = schedulerProvider.runTaskTimer(this::loop, 0, 20);
    }

    @SuppressWarnings("PMD.CognitiveComplexity")
    private QuestBiPredicate<Profile, Boolean> getStuff(final Argument<Trigger> trigger) {
        return (profile, inside) -> switch (trigger.getValue(profile)) {
            case INSIDE -> !inside;
            case OUTSIDE -> inside;
            case ENTER -> {
                if (playersInRange.containsKey(profile)) {
                    if (playersInRange.get(profile) || !inside) {
                        playersInRange.put(profile, inside);
                        yield true;
                    }
                } else {
                    playersInRange.put(profile, inside);
                    yield true;
                }
                yield false;
            }
            case LEAVE -> {
                if (playersInRange.containsKey(profile)) {
                    if (!playersInRange.get(profile) || inside) {
                        playersInRange.put(profile, inside);
                        yield true;
                    }
                } else {
                    playersInRange.put(profile, inside);
                    yield true;
                }
                yield false;
            }
        };
    }

    @Override
    public void close() {
        npcMoveTask.cancel();
        super.close();
    }

    private void loop() {
        final List<OnlineProfile> profiles = getService().getData().keySet().stream()
                .map(Profile::getOnlineProfile)
                .filter(Optional::isPresent)
                .map(Optional::get)
                .toList();
        for (final OnlineProfile onlineProfile : profiles) {
            final Player player = onlineProfile.getPlayer();
            if (schedulerProvider.isOwnedByCurrentRegion(player)) {
                getExceptionHandler().handle(() -> loopProfile(onlineProfile));
            } else {
                schedulerProvider.runTaskForEntity(player, () -> getExceptionHandler().handle(() -> loopProfile(onlineProfile)));
            }
        }
    }

    private void loopProfile(final OnlineProfile onlineProfile) throws QuestException {
        final QuestListException questListException = new QuestListException("Could not loop all online profiles");
        boolean inside = false;
        try {
            for (final NpcIdentifier npcId : npcIds.getValue(onlineProfile)) {
                if (isInRange(onlineProfile, npcId)) {
                    inside = true;
                    break;
                }
            }
        } catch (final QuestException e) {
            questListException.addException(onlineProfile.toString(), e);
        }
        checkPlayer(onlineProfile, inside);
        questListException.throwIfNotEmpty();
    }

    private boolean isInRange(final OnlineProfile onlineProfile, final NpcIdentifier npcId)
            throws QuestException {
        final Set<Npc<?>> npcs = npcManager.getAll(onlineProfile, npcId);
        for (final Npc<?> npc : npcs) {
            if (!npc.isSpawned()) {
                continue;
            }
            final Optional<Location> location = npc.getLocation();
            if (location.isEmpty()) {
                continue;
            }
            if (isInside(onlineProfile, location.get())) {
                return true;
            }
        }
        return false;
    }

    private boolean isInside(final OnlineProfile onlineProfile, final Location location) throws QuestException {
        if (!location.getWorld().equals(onlineProfile.getPlayer().getWorld())) {
            return false;
        }
        final double radius = this.radius.getValue(onlineProfile).doubleValue();
        final double distanceSquared = location.distanceSquared(onlineProfile.getPlayer().getLocation());
        final double radiusSquared = radius * radius;

        return distanceSquared <= radiusSquared;
    }

    private void checkPlayer(final Profile profile, final boolean inside) throws QuestException {
        if (checkStuff.test(profile, inside)) {
            return;
        }
        if (!getService().checkConditions(profile)) {
            return;
        }
        playersInRange.remove(profile);
        getService().complete(profile);
    }
}
