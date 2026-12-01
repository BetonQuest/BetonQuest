package org.betonquest.betonquest.kernel.processor.feature;

import org.betonquest.betonquest.api.QuestException;
import org.betonquest.betonquest.api.config.Localizations;
import org.betonquest.betonquest.api.config.quest.QuestPackage;
import org.betonquest.betonquest.api.identifier.ActionIdentifier;
import org.betonquest.betonquest.api.identifier.ConditionIdentifier;
import org.betonquest.betonquest.api.identifier.IdentifierFactory;
import org.betonquest.betonquest.api.identifier.ItemIdentifier;
import org.betonquest.betonquest.api.identifier.JournalEntryIdentifier;
import org.betonquest.betonquest.api.identifier.ObjectiveIdentifier;
import org.betonquest.betonquest.api.identifier.QuestCancelerIdentifier;
import org.betonquest.betonquest.api.instruction.Argument;
import org.betonquest.betonquest.api.instruction.section.SectionInstruction;
import org.betonquest.betonquest.api.logger.BetonQuestLogger;
import org.betonquest.betonquest.api.logger.BetonQuestLoggerFactory;
import org.betonquest.betonquest.api.service.action.ActionManager;
import org.betonquest.betonquest.api.service.condition.ConditionManager;
import org.betonquest.betonquest.api.service.instruction.Instructions;
import org.betonquest.betonquest.api.service.item.ItemManager;
import org.betonquest.betonquest.api.service.objective.ObjectiveManager;
import org.betonquest.betonquest.api.text.Text;
import org.betonquest.betonquest.data.PlayerDataStorage;
import org.betonquest.betonquest.feature.QuestCanceler;
import org.betonquest.betonquest.kernel.processor.SectionProcessor;
import org.betonquest.betonquest.text.ParsedSectionTextCreator;
import org.betonquest.betonquest.util.scheduler.SchedulerProvider;
import org.bukkit.Location;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Stores Quest Canceler.
 */
@SuppressWarnings("PMD.CouplingBetweenObjects")
public class CancelerProcessor extends SectionProcessor<QuestCancelerIdentifier, QuestCanceler> {

    /**
     * Logger factory to create new class-specific loggers.
     */
    private final BetonQuestLoggerFactory loggerFactory;

    /**
     * The {@link Localizations} instance.
     */
    private final Localizations localizations;

    /**
     * Text creator to parse text.
     */
    private final ParsedSectionTextCreator textCreator;

    /**
     * Player Data Storage.
     */
    private final PlayerDataStorage playerDataStorage;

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
     * The scheduler provider to teleport players with.
     */
    private final SchedulerProvider schedulerProvider;

    /**
     * Create a new Quest Canceler Processor to store them.
     *
     * @param log               the custom logger for this class
     * @param loggerFactory     the logger factory to create a new class-specific logger
     * @param localizations     the {@link Localizations} instance
     * @param instructionApi    the instruction api to use
     * @param actionManager     the action manager
     * @param conditionManager  the condition manager
     * @param objectiveManager  the objective manager
     * @param itemManager       the item manager
     * @param textCreator       the text creator to parse text
     * @param playerDataStorage the storage for player data
     * @param identifierFactory the identifier factory to create {@link QuestCancelerIdentifier}s for this type
     * @param schedulerProvider the scheduler provider to teleport players with
     */
    @SuppressWarnings("PMD.ExcessiveParameterList")
    public CancelerProcessor(final BetonQuestLogger log, final BetonQuestLoggerFactory loggerFactory,
                             final Localizations localizations, final Instructions instructionApi,
                             final ActionManager actionManager, final ConditionManager conditionManager, final ObjectiveManager objectiveManager,
                             final ItemManager itemManager, final ParsedSectionTextCreator textCreator, final PlayerDataStorage playerDataStorage,
                             final IdentifierFactory<QuestCancelerIdentifier> identifierFactory, final SchedulerProvider schedulerProvider) {
        super(log, instructionApi, identifierFactory, "Quest Canceler", "cancel");
        this.loggerFactory = loggerFactory;
        this.localizations = localizations;
        this.actionManager = actionManager;
        this.conditionManager = conditionManager;
        this.objectiveManager = objectiveManager;
        this.itemManager = itemManager;
        this.textCreator = textCreator;
        this.playerDataStorage = playerDataStorage;
        this.schedulerProvider = schedulerProvider;
    }

    @Override
    protected Map.Entry<QuestCancelerIdentifier, QuestCanceler> loadSection(final String sectionName, final SectionInstruction instruction) throws QuestException {
        final QuestPackage pack = instruction.getPackage();
        final Text name = textCreator.parseFromSection(pack, instruction.getSection(), "name");
        final String rawItem = instruction.read().value("item").string().getOptional(pack.getConfig().getString("item.cancel_button")).getValue(null);
        final ItemIdentifier item = rawItem == null ? null : instruction.chainForArgument(rawItem).identifier(ItemIdentifier.class).get().getValue(null);

        final Optional<Argument<Location>> location = instruction.read().value("location").location().getOptional();
        final Argument<List<ConditionIdentifier>> conditions = instruction.read().value("conditions").identifier(ConditionIdentifier.class).list().getOptional(Collections.emptyList());
        final Argument<List<ActionIdentifier>> actions = instruction.read().value("actions").identifier(ActionIdentifier.class).list().getOptional(Collections.emptyList());
        final Argument<List<ObjectiveIdentifier>> objectives = instruction.read().value("objectives").identifier(ObjectiveIdentifier.class).list().getOptional(Collections.emptyList());
        final Argument<List<String>> tags = instruction.read().value("tags").string().list().getOptional(Collections.emptyList());
        final Argument<List<String>> points = instruction.read().value("points").string().list().getOptional(Collections.emptyList());
        final Argument<List<JournalEntryIdentifier>> journal = instruction.read().value("journal").identifier(JournalEntryIdentifier.class).list().getOptional(Collections.emptyList());

        final QuestCanceler.CancelData cancelData = new QuestCanceler.CancelData(conditions, actions, objectives, tags, points, journal, location.orElse(null));
        final BetonQuestLogger logger = loggerFactory.create(QuestCanceler.class);
        final QuestCancelerIdentifier identifier = getIdentifier(pack, sectionName);
        final QuestCanceler questCanceler = new QuestCanceler(logger, actionManager, conditionManager, objectiveManager,
                itemManager, playerDataStorage, identifier, localizations, name, item, pack, cancelData, schedulerProvider);
        return Map.entry(identifier, questCanceler);
    }
}
