package org.betonquest.betonquest.api.quest.npc;

import org.betonquest.betonquest.api.QuestException;
import org.betonquest.betonquest.api.config.quest.QuestPackage;
import org.betonquest.betonquest.api.identifier.ConditionIdentifier;
import org.betonquest.betonquest.api.identifier.IdentifierFactory;
import org.betonquest.betonquest.api.identifier.NpcIdentifier;
import org.betonquest.betonquest.api.instruction.section.SectionInstruction;
import org.betonquest.betonquest.api.logger.BetonQuestLogger;
import org.betonquest.betonquest.api.profile.OnlineProfile;
import org.betonquest.betonquest.api.profile.ProfileProvider;
import org.betonquest.betonquest.api.scheduler.ScheduledTaskHandle;
import org.betonquest.betonquest.api.service.condition.ConditionManager;
import org.betonquest.betonquest.api.service.identifier.Identifiers;
import org.betonquest.betonquest.api.service.instruction.Instructions;
import org.betonquest.betonquest.api.service.npc.NpcManager;
import org.betonquest.betonquest.api.service.npc.NpcRegistry;
import org.betonquest.betonquest.kernel.scheduler.SchedulerProvider;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Hides (or shows) Npcs based on conditions defined in the {@code hide_npcs} section of a {@link QuestPackage}.
 */
@SuppressWarnings({"PMD.CouplingBetweenObjects", "PMD.TooManyMethods"})
public class DefaultNpcHider {

    /**
     * Custom {@link BetonQuestLogger} instance for this class.
     */
    protected final BetonQuestLogger log;

    /**
     * The npc processor to get nps.
     */
    private final NpcManager npcManager;

    /**
     * The condition manager to check conditions.
     */
    private final ConditionManager conditionManager;

    /**
     * The profile provider instance.
     */
    private final ProfileProvider profileProvider;

    /**
     * Npc types to get NpcIds from a Npc.
     */
    private final NpcRegistry npcTypes;

    /**
     * Identifier registry to get identifiers from.
     */
    private final Identifiers identifierRegistry;

    /**
     * Npc ids mapped to their hide conditions.
     */
    private final Map<NpcIdentifier, List<List<ConditionIdentifier>>> npcs;

    /**
     * Instruction API to resolve {@link SectionInstruction}s.
     */
    private final Instructions instructionApi;

    /**
     * The scheduler provider to schedule the refresh task.
     */
    private final SchedulerProvider schedulerProvider;

    /**
     * The task refreshing npc visibility.
     */
    @Nullable
    private ScheduledTaskHandle task;

    /**
     * Create and start a new Npc Hider.
     *
     * @param log                the custom logger for this class
     * @param npcManager         the processor to get nps
     * @param conditionManager   the condition manager to check conditions
     * @param profileProvider    the profile provider instance
     * @param npcRegistry        the NPC registry to get NpcIds from
     * @param identifierRegistry the identifier registry to get identifiers from
     * @param instructionApi     the instruction api to resolve sections
     * @param schedulerProvider  the scheduler provider to schedule the refresh task
     */
    public DefaultNpcHider(final BetonQuestLogger log, final NpcManager npcManager,
                           final ConditionManager conditionManager, final ProfileProvider profileProvider,
                           final NpcRegistry npcRegistry, final Identifiers identifierRegistry,
                           final Instructions instructionApi, final SchedulerProvider schedulerProvider) {
        this.log = log;
        this.identifierRegistry = identifierRegistry;
        this.instructionApi = instructionApi;
        this.npcManager = npcManager;
        this.conditionManager = conditionManager;
        this.profileProvider = profileProvider;
        this.npcTypes = npcRegistry;
        this.schedulerProvider = schedulerProvider;
        this.npcs = new HashMap<>();
    }

    /**
     * Load all npc hidings from the QuestPackage.
     *
     * @param pack to load from
     */
    public void load(final QuestPackage pack) {
        final ConfigurationSection section = pack.getConfig().getConfigurationSection("hide_npcs");
        if (section == null) {
            return;
        }
        for (final String idString : section.getKeys(false)) {
            try {
                final SectionInstruction sectionInstruction = instructionApi.createSection(pack, section);
                loadKey(sectionInstruction, idString);
            } catch (final QuestException e) {
                log.warn(pack, "Could not load hide_npcs '%s' in pack '%s': %s".formatted(idString, pack.getQuestPath(), e.getMessage()), e);
            }
        }
    }

    private void loadKey(final SectionInstruction instruction, final String idString) throws QuestException {
        final IdentifierFactory<NpcIdentifier> npcIdentifierFactory = identifierRegistry.getFactory(NpcIdentifier.class);
        final NpcIdentifier npcId = npcIdentifierFactory.parseIdentifier(instruction.getPackage(), idString);
        final List<ConditionIdentifier> conditions = instruction.read().value(idString)
                .identifier(ConditionIdentifier.class).list().get().getValue(null);
        npcs.computeIfAbsent(npcId, key -> new ArrayList<>()).add(conditions);
    }

    /**
     * Reloads the Npc Hider, restarting runnable etc.
     * Individual packs need to be loaded with the {@link #load(QuestPackage)}
     *
     * @param updateInterval the interval in ticks to check refresh hiding, non-positive values will deactivate updates
     */
    public void reload(final int updateInterval) {
        if (task != null) {
            task.cancel();
            task = null;
        }
        npcs.clear();
        if (updateInterval <= 0) {
            return;
        }
        task = schedulerProvider.runTaskTimer(this::applyVisibility, 0, updateInterval);
    }

    /**
     * Checks if the Npc should be invisible to the player.
     * <p>
     * This is primary used to cancel Npc spawn events.
     *
     * @param npcId   the id of the Npc
     * @param profile the profile to check conditions for
     * @return if the npc is stored and the hide conditions are met
     */
    public boolean isHidden(final NpcIdentifier npcId, final OnlineProfile profile) {
        final List<List<ConditionIdentifier>> conditions = npcs.get(npcId);
        return conditions != null && conditions.stream()
                .anyMatch(conditionsList -> conditionManager.testAll(profile, conditionsList));
    }

    /**
     * Allows to check if a Npc should be hidden.
     *
     * @param npc    the Npc to check
     * @param player the player to check conditions with
     * @return if the Npc is hidden with a Npc Hider
     */
    public boolean isHidden(final Npc<?> npc, final Player player) {
        final OnlineProfile onlineProfile = profileProvider.getProfile(player);
        final Set<NpcIdentifier> identifier = npcTypes.getIdentifier(npc, onlineProfile);
        if (identifier.isEmpty()) {
            return false;
        }
        for (final NpcIdentifier npcID : identifier) {
            if (isHidden(npcID, onlineProfile)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Updates the visibility of the specified Npc for this player.
     *
     * @param onlineProfile the online profile of the player
     * @param npcId         the id of the Npc
     */
    public void applyVisibility(final OnlineProfile onlineProfile, final NpcIdentifier npcId) {
        final List<List<ConditionIdentifier>> conditions = npcs.get(npcId);
        if (conditions == null) {
            return;
        }
        final Set<Npc<?>> npcs;
        try {
            npcs = npcManager.getAll(onlineProfile, npcId);
        } catch (final QuestException exception) {
            log.warn(npcId.getPackage(), "NPCHider could not update visibility for npc '%s': %s".formatted(npcId, exception.getMessage()), exception);
            return;
        }
        final List<Npc<?>> spawned = npcs.stream().filter(Npc::isSpawned).toList();
        if (spawned.isEmpty()) {
            return;
        }
        final boolean shouldHide = conditions.stream()
                .anyMatch(conditionsList -> conditionManager.testAll(onlineProfile, conditionsList));
        for (final Npc<?> npc : spawned) {
            if (shouldHide) {
                npc.hide(onlineProfile);
            } else {
                npc.show(onlineProfile);
            }
        }
    }

    /**
     * Updates the visibility of all Npcs for this player.
     *
     * @param onlineProfile the online profile of the player
     */
    public void applyVisibility(final OnlineProfile onlineProfile) {
        runForPlayer(onlineProfile, () -> applyVisibilityForPlayer(onlineProfile));
    }

    private void applyVisibilityForPlayer(final OnlineProfile onlineProfile) {
        for (final NpcIdentifier npcId : npcs.keySet()) {
            applyVisibility(onlineProfile, npcId);
        }
    }

    /**
     * Updates the visibility of this Npc for all players.
     *
     * @param npcId the id of the Npc
     */
    public void applyVisibility(final NpcIdentifier npcId) {
        for (final OnlineProfile onlineProfile : profileProvider.getOnlineProfiles()) {
            runForPlayer(onlineProfile, () -> applyVisibility(onlineProfile, npcId));
        }
    }

    /**
     * Updates the visibility of all Npcs for all OnlineProfiles.
     */
    public void applyVisibility() {
        for (final OnlineProfile onlineProfile : profileProvider.getOnlineProfiles()) {
            runForPlayer(onlineProfile, () -> applyVisibilityForPlayer(onlineProfile));
        }
    }

    private void runForPlayer(final OnlineProfile onlineProfile, final Runnable task) {
        final Player player = onlineProfile.getPlayer();
        if (schedulerProvider.isOwnedByCurrentRegion(player)) {
            task.run();
        } else {
            schedulerProvider.runTaskForEntity(player, task);
        }
    }
}
