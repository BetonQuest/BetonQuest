package org.betonquest.betonquest.feature;

import net.kyori.adventure.text.Component;
import org.betonquest.betonquest.api.QuestException;
import org.betonquest.betonquest.api.common.component.VariableReplacement;
import org.betonquest.betonquest.api.config.Localizations;
import org.betonquest.betonquest.api.config.quest.QuestPackage;
import org.betonquest.betonquest.api.identifier.ActionIdentifier;
import org.betonquest.betonquest.api.identifier.ConditionIdentifier;
import org.betonquest.betonquest.api.identifier.ItemIdentifier;
import org.betonquest.betonquest.api.identifier.JournalEntryIdentifier;
import org.betonquest.betonquest.api.identifier.ObjectiveIdentifier;
import org.betonquest.betonquest.api.identifier.QuestCancelerIdentifier;
import org.betonquest.betonquest.api.instruction.Argument;
import org.betonquest.betonquest.api.instruction.argument.parser.PackageIdentifierParser;
import org.betonquest.betonquest.api.logger.BetonQuestLogger;
import org.betonquest.betonquest.api.profile.OnlineProfile;
import org.betonquest.betonquest.api.profile.Profile;
import org.betonquest.betonquest.api.service.action.ActionManager;
import org.betonquest.betonquest.api.service.condition.ConditionManager;
import org.betonquest.betonquest.api.service.item.ItemManager;
import org.betonquest.betonquest.api.service.objective.ObjectiveManager;
import org.betonquest.betonquest.api.text.Text;
import org.betonquest.betonquest.data.PlayerDataStorage;
import org.betonquest.betonquest.database.PlayerData;
import org.betonquest.betonquest.feature.journal.Journal;
import org.betonquest.betonquest.quest.action.IngameNotificationSender;
import org.betonquest.betonquest.quest.action.NotificationLevel;
import org.betonquest.betonquest.util.scheduler.SchedulerProvider;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.function.Consumer;

/**
 * Represents a quest canceler, which cancels quests for players.
 */
@SuppressWarnings("PMD.CouplingBetweenObjects")
public class QuestCanceler {

    /**
     * Custom {@link BetonQuestLogger} instance for this class.
     */
    private final BetonQuestLogger log;

    /**
     * The action manager.
     */
    private final ActionManager actionManager;

    /**
     * The condition manager.
     */
    private final ConditionManager conditionManager;

    /**
     * The objective manager.
     */
    private final ObjectiveManager objectiveManager;

    /**
     * The item manager.
     */
    private final ItemManager itemManager;

    /**
     * Player Data storage.
     */
    private final PlayerDataStorage playerStorage;

    /**
     * Identifier of the canceler.
     */
    private final QuestCancelerIdentifier cancelerID;

    /**
     * Names to displaying in different languages.
     */
    private final Text names;

    /**
     * Relevant data to cancel.
     */
    private final CancelData data;

    /**
     * Source package.
     */
    private final QuestPackage pack;

    /**
     * Custom item used for displaying.
     */
    @Nullable
    private final ItemIdentifier item;

    /**
     * The notification for canceling the quest.
     */
    private final IngameNotificationSender notificationSender;

    /**
     * The scheduler provider to teleport the player with.
     */
    private final SchedulerProvider schedulerProvider;

    /**
     * Creates a new canceler.
     *
     * @param log              the custom logger for this class
     * @param actionManager    the action manager
     * @param conditionManager the condition manager
     * @param objectiveManager the objective manager
     * @param itemManager      the item manager
     * @param playerStorage    the player data storage
     * @param cancelerID       the log identifier
     * @param localizations    the {@link Localizations} instance
     * @param names            the names used for displaying in different languages
     * @param item             the custom item used for displaying
     * @param pack              the {@link QuestPackage} of the canceler
     * @param cancelData        the relevant data to cancel a quest
     * @param schedulerProvider the scheduler provider to teleport the player with
     */
    @SuppressWarnings("PMD.ExcessiveParameterList")
    public QuestCanceler(final BetonQuestLogger log, final ActionManager actionManager, final ConditionManager conditionManager, final ObjectiveManager objectiveManager,
                         final ItemManager itemManager, final PlayerDataStorage playerStorage, final QuestCancelerIdentifier cancelerID, final Localizations localizations,
                         final Text names, @Nullable final ItemIdentifier item, final QuestPackage pack, final CancelData cancelData,
                         final SchedulerProvider schedulerProvider) {
        this.log = log;
        this.actionManager = actionManager;
        this.conditionManager = conditionManager;
        this.objectiveManager = objectiveManager;
        this.itemManager = itemManager;
        this.playerStorage = playerStorage;
        this.cancelerID = cancelerID;
        this.names = names;
        this.item = item;
        this.data = cancelData;
        this.pack = pack;
        this.notificationSender = new IngameNotificationSender(log, localizations, pack, cancelerID.getFull(), NotificationLevel.INFO, "quest_canceled");
        this.schedulerProvider = schedulerProvider;
    }

    /**
     * Checks conditions of this canceler to decide if it is cancelable.
     *
     * @param profile the {@link Profile} of the player
     * @return true if all conditions are met, false otherwise
     * @throws QuestException if the conditions cannot be checked
     */
    public boolean isCancelable(final Profile profile) throws QuestException {
        return conditionManager.testAll(profile, data.conditions.getValue(profile));
    }

    /**
     * Cancels the quest for specified player.
     * The conditions need to be checked with {@link #isCancelable(Profile)}.
     *
     * @param onlineProfile the {@link OnlineProfile} of the player
     * @param bypass        whether the defined conditions should be ignored
     */
    public void cancel(final OnlineProfile onlineProfile, final boolean bypass) {
        try {
            if (!bypass && !isCancelable(onlineProfile)) {
                log.debug(pack, "Attempted to cancel the quest '%s' for %s, but the conditions are not met."
                        .formatted(cancelerID, onlineProfile));
                return;
            }
        } catch (final QuestException e) {
            log.warn(pack, "Could not check conditions for canceling the quest '%s' for %s.".formatted(cancelerID, onlineProfile), e);
            return;
        }
        log.debug(pack, "Canceling the quest '%s' for %s.".formatted(cancelerID, onlineProfile));
        final PlayerData playerData = playerStorage.get(onlineProfile);
        removeSimple(onlineProfile, data.tags, "tag", playerData.tags()::remove);
        removeSimple(onlineProfile, data.points, "point", playerData.points()::remove);
        cancelObjectives(onlineProfile, playerData);
        removeEntries(onlineProfile, playerData);
        executeActions(onlineProfile);
        teleport(onlineProfile);
        log.debug(pack, "Quest removed!");
        final Component questName = getName(onlineProfile);
        notificationSender.sendNotification(onlineProfile, new VariableReplacement("name", questName));
    }

    private void removeSimple(final Profile profile, final Argument<List<String>> toRemove, final String logIdentifier,
                              final Consumer<String> action) {
        try {
            for (final String entry : toRemove.getValue(profile)) {
                log.debug(pack, "  Removing %s '%s'.".formatted(logIdentifier, entry));
                action.accept(PackageIdentifierParser.INSTANCE.apply(pack, entry));
            }
        } catch (final QuestException e) {
            log.warn(pack, "Cannot remove '%s' in QuestCanceler '%s': %s".formatted(logIdentifier, cancelerID, e.getMessage()), e);
        }
    }

    private void cancelObjectives(final Profile profile, final PlayerData playerData) {
        try {
            for (final ObjectiveIdentifier objectiveID : data.objectives.getValue(profile)) {
                log.debug(objectiveID.getPackage(), "  Removing objective '%s'.".formatted(objectiveID));
                objectiveManager.cancel(profile, objectiveID);
                playerData.removeRawObjective(objectiveID);
            }
        } catch (final QuestException e) {
            log.warn(pack, "Cannot cancel objectives in QuestCanceler '%s': %s".formatted(cancelerID, e.getMessage()), e);
        }
    }

    private void removeEntries(final Profile profile, final PlayerData playerData) {
        try {
            final Journal journal = playerData.getJournal();
            for (final JournalEntryIdentifier entry : data.journal.getValue(profile)) {
                log.debug(pack, "  Removing journal entry '%s'.".formatted(entry));
                journal.removePointer(entry);
            }
            journal.update();
        } catch (final QuestException e) {
            log.warn(pack, "Cannot remove journal entries in QuestCanceler '%s': %s".formatted(cancelerID, e.getMessage()), e);
        }
    }

    private void executeActions(final OnlineProfile onlineProfile) {
        try {
            actionManager.run(onlineProfile, data.actions.getValue(onlineProfile));
        } catch (final QuestException e) {
            log.warn(pack, "Cannot execute actions in QuestCanceler '%s': %s".formatted(cancelerID, e.getMessage()), e);
        }
    }

    private void teleport(final OnlineProfile onlineProfile) {
        if (data.location == null) {
            return;
        }
        try {
            log.debug(pack, "  Teleporting to new location.");
            schedulerProvider.teleportAsync(onlineProfile.getPlayer(), data.location.getValue(onlineProfile));
        } catch (final QuestException e) {
            log.warn(pack, "Could not teleport to '%s'.".formatted(data.location), e);
        }
    }

    /**
     * Returns a name of this quest canceler in the language of the player,
     * default language, English, or if none of the above are specified,
     * "Quest". In that case, it will also log an error to the console.
     *
     * @param profile the {@link Profile} of the player
     * @return the name of the quest canceler
     */
    public Component getName(final Profile profile) {
        try {
            return names.asComponent(profile);
        } catch (final QuestException e) {
            log.warn(pack, "Could not resolve Quest name in canceler '%s': %s".formatted(cancelerID, e.getMessage()), e);
            return Component.text("Quest");
        }
    }

    /**
     * Get the representing Item.
     *
     * @param profile the profile to build the item for
     * @return built item to visualize this canceler
     */
    public ItemStack getItem(final Profile profile) {
        ItemStack stack = new ItemStack(Material.BONE);
        if (item != null) {
            try {
                stack = itemManager.getItem(profile, item).generate(1);
            } catch (final QuestException e) {
                log.warn(pack, "Could not load cancel button: %s".formatted(e.getMessage()), e);
            }
        }
        stack.editMeta(meta -> meta.displayName(getName(profile)));
        return stack;
    }

    /**
     * Relevant data for the cancel process.
     *
     * @param conditions the conditions which need to be fulfilled to use the canceler
     * @param actions    the actions to fire when the canceler is used
     * @param objectives the objectives to stop
     * @param tags       the tags  to remove
     * @param points     the points to remove
     * @param journal    the journal entries to remove
     * @param location   the location to teleport the player to
     */
    public record CancelData(Argument<List<ConditionIdentifier>> conditions, Argument<List<ActionIdentifier>> actions,
                             Argument<List<ObjectiveIdentifier>> objectives, Argument<List<String>> tags,
                             Argument<List<String>> points, Argument<List<JournalEntryIdentifier>> journal,
                             @Nullable Argument<Location> location) {

    }
}
