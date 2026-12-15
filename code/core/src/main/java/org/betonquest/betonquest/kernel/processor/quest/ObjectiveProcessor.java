package org.betonquest.betonquest.kernel.processor.quest;

import dev.faststats.data.Metric;
import org.betonquest.betonquest.api.QuestException;
import org.betonquest.betonquest.api.config.quest.QuestPackage;
import org.betonquest.betonquest.api.data.TagHolder;
import org.betonquest.betonquest.api.identifier.IdentifierFactory;
import org.betonquest.betonquest.api.identifier.ObjectiveIdentifier;
import org.betonquest.betonquest.api.instruction.Instruction;
import org.betonquest.betonquest.api.instruction.argument.parser.PackageIdentifierParser;
import org.betonquest.betonquest.api.logger.BetonQuestLogger;
import org.betonquest.betonquest.api.profile.OnlineProfile;
import org.betonquest.betonquest.api.profile.Profile;
import org.betonquest.betonquest.api.quest.objective.Objective;
import org.betonquest.betonquest.api.quest.objective.ObjectiveFactory;
import org.betonquest.betonquest.api.quest.objective.ObjectiveState;
import org.betonquest.betonquest.api.quest.objective.service.ObjectiveService;
import org.betonquest.betonquest.api.quest.objective.service.ObjectiveServiceProvider;
import org.betonquest.betonquest.api.service.instruction.Instructions;
import org.betonquest.betonquest.api.service.objective.ObjectiveManager;
import org.betonquest.betonquest.bstats.CompositeInstructionMetricsSupplier;
import org.betonquest.betonquest.bstats.MetricsHolder;
import org.betonquest.betonquest.data.PlayerDataStorage;
import org.betonquest.betonquest.database.PlayerData;
import org.betonquest.betonquest.kernel.processor.QuestProcessor;
import org.betonquest.betonquest.kernel.registry.quest.ObjectiveTypeRegistry;
import org.betonquest.betonquest.util.MetricsUtils;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Listener;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.PluginManager;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Supplier;

/**
 * Stores Objectives and starts/stops/resumes them.
 */
@SuppressWarnings({"PMD.CouplingBetweenObjects", "PMD.TooManyMethods", "PMD.GodClass"})
public class ObjectiveProcessor extends QuestProcessor<ObjectiveIdentifier, Objective> implements ObjectiveManager, MetricsHolder {

    /**
     * Instruction API.
     */
    protected final Instructions instructionApi;

    /**
     * Manager to register listener.
     */
    private final PluginManager pluginManager;

    /**
     * Plugin instance to associate registered listeners with.
     */
    private final Plugin plugin;

    /**
     * Storage for player data storage.
     */
    private final Supplier<PlayerDataStorage> playerDataStorage;

    /**
     * Loaded auto-once objectives.
     */
    private final Set<ObjectiveIdentifier> autoOnceObjectiveIds;

    /**
     * The available objective types.
     */
    private final ObjectiveTypeRegistry types;

    /**
     * The event service for objectives.
     */
    private final ObjectiveServiceProvider objectiveService;

    /**
     * Cached type count metrics.
     */
    private Map<String, Integer> cachedTypeCountMetrics;

    /**
     * Create a new Objective Processor to store Objectives and starts/stops/resumes them.
     *
     * @param log                        the custom logger for this class
     * @param objectiveTypeRegistry      the available objective types
     * @param objectiveIdentifierFactory the factory to create objective identifiers
     * @param instructionApi             the instruction api
     * @param pluginManager              the manager to register listener
     * @param playerDataStorage          the storage for player data
     * @param service                    the event service for objectives
     * @param plugin                     the plugin instance to associate registered listener with
     */
    public ObjectiveProcessor(final BetonQuestLogger log, final ObjectiveTypeRegistry objectiveTypeRegistry,
                              final IdentifierFactory<ObjectiveIdentifier> objectiveIdentifierFactory,
                              final PluginManager pluginManager, final ObjectiveServiceProvider service,
                              final Instructions instructionApi, final Plugin plugin, final Supplier<PlayerDataStorage> playerDataStorage) {
        super(log, objectiveIdentifierFactory, "Objective", "objectives");
        this.instructionApi = instructionApi;
        this.pluginManager = pluginManager;
        this.objectiveService = service;
        this.types = objectiveTypeRegistry;
        this.plugin = plugin;
        this.playerDataStorage = playerDataStorage;
        this.autoOnceObjectiveIds = new HashSet<>();
        this.cachedTypeCountMetrics = Collections.emptyMap();
    }

    /**
     * Get the tag used to mark an already started auto-once objective.
     *
     * @param objectiveID the id of a auto-once objective
     * @return the tag which marks that the given auto-once objective has already been started for the player
     */
    public static String getTag(final ObjectiveIdentifier objectiveID) {
        return PackageIdentifierParser.INSTANCE.apply(objectiveID.getPackage(), "auto-once-" + objectiveID.get());
    }

    @Override
    public Map.Entry<String, CompositeInstructionMetricsSupplier<?>> metricsSupplier() {
        return Map.entry(internal, new CompositeInstructionMetricsSupplier<>(values::keySet, types::keySet));
    }

    @Override
    public Set<Metric<?>> getMetrics() {
        final Set<Metric<?>> metrics = new HashSet<>(super.getMetrics());
        metrics.add(Metric.numberMap(internal + "_type_count", () -> cachedTypeCountMetrics));
        return metrics;
    }

    @Override
    public void reloadMetrics() {
        super.reloadMetrics();
        this.cachedTypeCountMetrics = MetricsUtils.typeCountMetrics(values.keySet(), types.keySet(), instructionApi);
    }

    @Override
    public void load(final QuestPackage pack) {
        final ConfigurationSection section = pack.getConfig().getConfigurationSection(internal);
        if (section == null) {
            return;
        }
        for (final String key : section.getKeys(true)) {
            if (section.isConfigurationSection(key)) {
                continue;
            }
            if (key.contains(" ")) {
                log.warn(pack, "%s name cannot contain spaces: '%s' in pack '%s'.".formatted(readable, key, pack.getQuestPath()));
                continue;
            }
            try {
                loadKey(key, pack);
            } catch (final QuestException e) {
                log.warn(pack, "Error while loading %s '%s' in pack '%s': %s".formatted(readable, key, pack.getQuestPath(), e.getMessage()), e);
            }
        }
    }

    private void loadKey(final String key, final QuestPackage pack) throws QuestException {
        final ObjectiveIdentifier identifier = getIdentifier(pack, key);
        final Instruction instruction = instructionApi.create(identifier, identifier.readRawInstruction());
        final String type = instruction.getPart(0);
        final ObjectiveFactory factory = types.getFactory(type);
        try {
            final ObjectiveService service = objectiveService.getFactoryService(identifier);
            final Objective parsed = factory.parseInstruction(instruction, service);
            values.put(identifier, parsed);
            postCreation(identifier, parsed);
            log.debug(pack, "  %s '%s' loaded.".formatted(readable, identifier));
        } catch (final QuestException e) {
            throw new QuestException("Error in '%s' %s of type '%s': %s".formatted(identifier, readable, type, e.getMessage()), e);
        }
    }

    private void closeObjective(final Objective objective) {
        objective.close();
        final ObjectiveService service = objective.getService();
        for (final Map.Entry<Profile, String> entry : service.getData().entrySet()) {
            final Profile profile = entry.getKey();
            playerDataStorage.get().get(profile).addRawObjective(service.getObjectiveID(), entry.getValue());
        }
    }

    @Override
    public void clear() {
        objectiveService.clear();
        autoOnceObjectiveIds.clear();
        for (final Objective objective : values.values()) {
            closeObjective(objective);
            if (objective instanceof Listener) {
                HandlerList.unregisterAll((Listener) objective);
                log.warn(objective.getPackage(), "'%s': Deprecated feature usage. Objectives will no longer support listeners in future versions. Use the objective service instead."
                        .formatted(objective.getObjectiveID()));
            }
        }
        super.clear();
    }

    private void postCreation(final ObjectiveIdentifier identifier, final Objective objective) {
        boolean autoOnce = false;
        try {
            autoOnce = instructionApi.create(identifier, identifier.readRawInstruction()).bool()
                    .getFlag("auto-once", true).getValue(null).orElse(false);
        } catch (final QuestException e) {
            log.error(identifier.getPackage(), "Error while loading auto-once flag for objective '%s': %s".formatted(identifier, e.getMessage()), e);
        }
        if (autoOnce) {
            autoOnceObjectiveIds.add(identifier);
        }
        if (objective instanceof Listener) {
            pluginManager.registerEvents((Listener) objective, plugin);
            log.warn(identifier.getPackage(), "'%s': Deprecated feature usage. Objectives will no longer support listeners in future versions. Use the objective service instead."
                    .formatted(objective.getObjectiveID()));
        }
    }

    private void newPlayer(final Profile profile, final ObjectiveIdentifier objectiveID) {
        try {
            final Objective objective = get(objectiveID);
            final String defaultInstruction = objective.getService().getDefaultData(profile);
            objectiveService.start(objective.getObjectiveID(), profile, defaultInstruction, ObjectiveState.NEW);
            playerDataStorage.get().get(profile).addObjToDB(objectiveID, defaultInstruction);
        } catch (final QuestException e) {
            log.warn(objectiveID.getPackage(), "Could not create new objective '%s' for profile %s. The objective instruction could not be resolved: %s"
                    .formatted(objectiveID, profile, e.getMessage()), e);
        }
    }

    @Override
    public void cancel(final Profile profile, final ObjectiveIdentifier objectiveID) {
        final Objective objective = values.get(objectiveID);
        if (objective == null) {
            log.error(objectiveID.getPackage(), "Objective '%s' could not be cancelled - not found.".formatted(objectiveID));
            return;
        }
        if (!objective.getService().containsProfile(profile)) {
            log.debug(objectiveID.getPackage(), "Objective '%s' could not be cancelled - profile %s does not have it.".formatted(objectiveID, profile));
            return;
        }
        try {
            objectiveService.stop(objective.getObjectiveID(), profile, ObjectiveState.CANCELED);
        } catch (final QuestException e) {
            log.error(objectiveID.getPackage(), "Could not cancel objective '%s': %s".formatted(objectiveID, e.getMessage()), e);
        }
    }

    @Override
    public Objective getObjective(final ObjectiveIdentifier objectiveIdentifier) throws QuestException {
        return get(objectiveIdentifier);
    }

    @Override
    public void pause(final Profile profile, final ObjectiveIdentifier objectiveID) {
        final Objective objective = values.get(objectiveID);
        if (objective == null) {
            log.error(objectiveID.getPackage(), "Objective '%s' could not be paused - not found.".formatted(objectiveID));
            return;
        }
        if (!objective.getService().containsProfile(profile)) {
            log.debug(objectiveID.getPackage(), "Objective '%s' could not be paused - profile %s does not have it.".formatted(objectiveID, profile));
            return;
        }
        try {
            objectiveService.stop(objective.getObjectiveID(), profile, ObjectiveState.PAUSED);
        } catch (final QuestException e) {
            log.error(objectiveID.getPackage(), "Could not pause objective '%s': %s".formatted(objectiveID, e.getMessage()), e);
        }
    }

    @Override
    public void start(final Profile profile, final ObjectiveIdentifier objectiveID) {
        final Objective objective = values.get(objectiveID);
        if (objective == null) {
            log.error(objectiveID.getPackage(), "Tried to start objective '%s' but it is not loaded! Check for errors on /bq reload!".formatted(objectiveID));
            return;
        }
        if (objective.getService().containsProfile(profile)) {
            log.debug(objectiveID.getPackage(), "%s already has the '%s' objective. Request to start the objective discarded.".formatted(profile, objectiveID));
            return;
        }
        newPlayer(profile, objectiveID);
    }

    @Override
    public void start(final Profile profile, final ObjectiveIdentifier objectiveID, final String instruction) {
        final Objective objective = values.get(objectiveID);
        if (objective == null) {
            log.warn(objectiveID.getPackage(), "Objective '%s' does not exist.".formatted(objectiveID));
            return;
        }
        if (objective.getService().containsProfile(profile)) {
            log.debug(objectiveID.getPackage(), "%s already has the '%s' objective!".formatted(profile, objectiveID));
            return;
        }
        try {
            objectiveService.start(objective.getObjectiveID(), profile, instruction, ObjectiveState.ACTIVE);
        } catch (final QuestException e) {
            log.error(objectiveID.getPackage(), "Could not resume objective '%s': %s".formatted(objectiveID, e.getMessage()), e);
        }
    }

    @Override
    public List<Objective> getForProfile(final Profile profile) {
        final List<Objective> list = new ArrayList<>();
        for (final Objective objective : values.values()) {
            if (objective.getService().containsProfile(profile)) {
                list.add(objective);
            }
        }
        return list;
    }

    /**
     * Renames the objective instance.
     *
     * @param name   the current name
     * @param rename the name it should have now
     */
    public void renameObjective(final ObjectiveIdentifier name, final ObjectiveIdentifier rename) {
        final Objective objective = values.remove(name);
        values.put(rename, objective);
        if (objective != null) {
            objective.getService().renameObjective(rename);
        }
    }

    /**
     * Starts all unstarted auto-once objectives for the player.
     *
     * @param profile     the {@link Profile} of the player
     * @param dataStorage the storage providing player data
     */
    public void startAll(final OnlineProfile profile, final PlayerDataStorage dataStorage) {
        final PlayerData data = dataStorage.get(profile);
        data.startObjectives();
        final TagHolder tagHolder = data.tags();
        for (final ObjectiveIdentifier id : autoOnceObjectiveIds) {
            final Objective objective = values.get(id);
            final String tag = getTag(id);
            if (objective == null || tagHolder.has(tag)) {
                continue;
            }
            if (objective.getService().containsProfile(profile)) {
                log.debug(id.getPackage(), "Profile %s already has objective '%s', adding tag...".formatted(profile, id));
            } else {
                newPlayer(profile, id);
            }
            tagHolder.add(tag);
        }
    }

    /**
     * Get all auto-once objectives.
     *
     * @return a new list of all loaded auto-once objectives
     */
    public List<ObjectiveIdentifier> getAutoOnceObjectives() {
        return new ArrayList<>(autoOnceObjectiveIds);
    }
}
