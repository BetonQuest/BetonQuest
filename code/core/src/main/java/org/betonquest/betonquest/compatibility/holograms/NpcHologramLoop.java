package org.betonquest.betonquest.compatibility.holograms;

import org.betonquest.betonquest.api.QuestException;
import org.betonquest.betonquest.api.config.ConfigAccessor;
import org.betonquest.betonquest.api.identifier.IdentifierFactory;
import org.betonquest.betonquest.api.identifier.NpcIdentifier;
import org.betonquest.betonquest.api.instruction.section.SectionInstruction;
import org.betonquest.betonquest.api.logger.BetonQuestLogger;
import org.betonquest.betonquest.api.logger.BetonQuestLoggerFactory;
import org.betonquest.betonquest.api.profile.ProfileProvider;
import org.betonquest.betonquest.api.quest.npc.Npc;
import org.betonquest.betonquest.api.scheduler.ScheduledTaskHandle;
import org.betonquest.betonquest.api.service.condition.ConditionManager;
import org.betonquest.betonquest.api.service.instruction.Instructions;
import org.betonquest.betonquest.api.service.npc.NpcManager;
import org.betonquest.betonquest.api.service.npc.NpcRegistry;
import org.betonquest.betonquest.api.text.TextParser;
import org.betonquest.betonquest.database.Connector;
import org.betonquest.betonquest.kernel.processor.PostLoadTask;
import org.betonquest.betonquest.kernel.scheduler.SchedulerProvider;
import org.bukkit.Location;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.util.Vector;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Hides and shows holograms to players at a Npcs location. Based on conditions.
 */
@SuppressWarnings("PMD.CouplingBetweenObjects")
public class NpcHologramLoop extends HologramLoop implements PostLoadTask {

    /**
     * The task that lets holograms follow NPCs.
     */
    private final ScheduledTaskHandle followTask;

    /**
     * List of all {@link NpcHologram}s.
     */
    private final List<NpcHologram> npcHolograms;

    /**
     * Scheduler provider for task scheduling.
     */
    private final SchedulerProvider schedulerProvider;

    /**
     * The npc manager to get npcs from.
     */
    private final NpcManager npcManager;

    /**
     * The Npc Registry to create identifier strings from Npcs.
     */
    private final NpcRegistry npcRegistry;

    /**
     * Starts a loop, which checks hologram conditions and shows them to players.
     *
     * @param loggerFactory     logger factory to use
     * @param log               the logger that will be used for logging
     * @param connector         the connector to use for database access
     * @param instructions      the instruction api to use
     * @param schedulerProvider the scheduler provider to schedule tasks
     * @param hologramProvider  the hologram provider to create new holograms
     * @param configAccessor    the config accessor to read config values from
     * @param identifierFactory the identifier factory to create {@link HologramIdentifier}s for this type
     * @param conditionManager  the condition manager
     * @param npcManager        the npc manager to get npcs from
     * @param npcRegistry       the registry to create identifier strings from Npcs
     * @param textParser        the text parser used to parse text and colors
     * @param profileProvider   the profile provider instance
     */
    @SuppressWarnings("PMD.ExcessiveParameterList")
    public NpcHologramLoop(final BetonQuestLoggerFactory loggerFactory, final BetonQuestLogger log,
                           final Connector connector, final Instructions instructions,
                           final SchedulerProvider schedulerProvider, final HologramProvider hologramProvider,
                           final ConfigAccessor configAccessor,
                           final IdentifierFactory<HologramIdentifier> identifierFactory, final ConditionManager conditionManager,
                           final NpcManager npcManager, final NpcRegistry npcRegistry, final TextParser textParser,
                           final ProfileProvider profileProvider) {
        super(loggerFactory, log, instructions, identifierFactory, "Npc Hologram", "npc_holograms",
                connector, hologramProvider, textParser, configAccessor, conditionManager, profileProvider);
        this.schedulerProvider = schedulerProvider;
        this.npcManager = npcManager;
        this.npcRegistry = npcRegistry;
        npcHolograms = new ArrayList<>();
        followTask = schedulerProvider.runTaskTimer(
                () -> npcHolograms.stream().filter(NpcHologram::follow)
                        .forEach(this::scheduleNpcHologramUpdate), 1L, 1L);
    }

    @Override
    public void clear() {
        npcHolograms.clear();
        super.clear();
    }

    /**
     * Stops the follow task and clears the holograms.
     */
    public void close() {
        followTask.cancel();
        clear();
    }

    @Override
    protected List<BetonHologram> getHologramsFor(final SectionInstruction instruction) throws QuestException {
        final ConfigurationSection section = instruction.getSection();
        final Vector vector = new Vector(0, 3, 0);
        final String stringVector = section.getString("vector");
        if (stringVector != null) {
            vector.add(instruction.chainForArgument("(" + stringVector + ")").vector().get().getValue(null));
        }
        final List<NpcIdentifier> npcIDs = instruction.read().value("npcs").identifier(NpcIdentifier.class).list().get().getValue(null);
        final boolean follow = section.getBoolean("follow", false);
        final Map<NpcIdentifier, Map<Object, BetonHologram>> npcBetonHolograms = new HashMap<>();
        npcIDs.forEach(npcID -> npcBetonHolograms.put(npcID, new ConcurrentHashMap<>()));
        final List<BetonHologram> holograms = Collections.synchronizedList(new ArrayList<>());
        npcHolograms.add(new NpcHologram(npcBetonHolograms, holograms, vector, follow));
        return holograms;
    }

    /**
     * Delays the start task one tick further to allow loading of NPCs on server start.
     */
    @SuppressWarnings("PMD.CognitiveComplexity")
    @Override
    public void startAll() {
        log.debug("Delaying NPC Hologram creation...");
        schedulerProvider.runTask(() -> {
            log.debug("Loading delayed NPC Holograms.");
            npcHolograms.forEach(holo -> {
                for (final Map.Entry<NpcIdentifier, Map<Object, BetonHologram>> entry : holo.npcHolograms.entrySet()) {
                    final NpcIdentifier npcID = entry.getKey();
                    final Set<Npc<?>> npcs;
                    try {
                        npcs = npcManager.getAll(null, npcID);
                    } catch (final QuestException exception) {
                        log.warn(npcID.getPackage(), "Could not get Npc for id '%s' at hologram creation: %s"
                                .formatted(npcID, exception.getMessage()), exception);
                        continue;
                    }
                    final Map<Object, BetonHologram> holograms = new ConcurrentHashMap<>();
                    entry.setValue(holograms);
                    for (final Npc<?> npc : npcs) {
                        if (!npc.isSpawned()) {
                            continue;
                        }
                        final Optional<Location> location = npc.getLocation();
                        if (location.isEmpty()) {
                            log.debug(npcID.getPackage(), "Spawned Npc '%s' has no location at hologram creation.".formatted(npcID));
                            continue;
                        }
                        final BetonHologram hologram = hologramProvider.createHologram(location.get().add(holo.vector));
                        holograms.put(npc.getOriginal(), hologram);
                        holo.holograms.add(hologram);
                        updateBetonHologram(hologram);
                    }
                }
            });
            log.debug("Loaded NPC Holograms.");
        });
    }

    /**
     * Dispatches the update of a single NpcHologram to the schedulers owning the npc locations.
     * <p>
     * The npc locations and the hologram state are region-bound on Folia, so the global follow timer only
     * resolves the npcs and schedules one update per npc on its location scheduler instead of touching the
     * holograms itself.
     *
     * @param npcHologram the hologram group to update
     */
    private void scheduleNpcHologramUpdate(final NpcHologram npcHologram) {
        npcHologram.npcHolograms().forEach((npcID, hologramsByNpc) -> {
            final Set<Npc<?>> npcs;
            try {
                npcs = npcManager.getAll(null, npcID);
            } catch (final QuestException exception) {
                log.warn(npcID.getPackage(), "Could not get Npc for id '%s' in hologram loop: %s"
                        .formatted(npcID, exception.getMessage()), exception);
                return;
            }
            final Set<Object> presentNpcs = new HashSet<>();
            for (final Npc<?> npc : npcs) {
                final Optional<Location> location = npc.getLocation();
                if (npc.isSpawned() && location.isPresent()) {
                    presentNpcs.add(npc.getOriginal());
                    schedulerProvider.runTaskForLocation(location.orElseThrow(),
                            () -> updateNpcHologramForNpc(npcHologram, hologramsByNpc, npc));
                }
            }
            removeStaleHolograms(npcHologram, hologramsByNpc, presentNpcs);
        });
    }

    private void updateNpcHologramForNpc(final NpcHologram npcHologram,
                                         final Map<Object, BetonHologram> hologramsByNpc, final Npc<?> npc) {
        if (!npc.isSpawned()) {
            return;
        }
        final Optional<Location> npcLocation = npc.getLocation();
        if (npcLocation.isEmpty()) {
            return;
        }
        final BetonHologram hologram = hologramsByNpc.get(npc.getOriginal());
        final Location location = npcLocation.get().add(npcHologram.vector());
        if (hologram == null) {
            final BetonHologram newHologram = hologramProvider.createHologram(location);
            hologramsByNpc.put(npc.getOriginal(), newHologram);
            npcHologram.holograms().add(newHologram);
            updateBetonHologram(newHologram);
        } else {
            if (hologram.isDisabled()) {
                hologram.enable();
            }
            hologram.move(location);
        }
    }

    private void removeStaleHolograms(final NpcHologram npcHologram,
                                      final Map<Object, BetonHologram> hologramsByNpc, final Set<Object> presentNpcs) {
        for (final Object original : new ArrayList<>(hologramsByNpc.keySet())) {
            if (!presentNpcs.contains(original)) {
                final BetonHologram hologram = hologramsByNpc.remove(original);
                if (hologram != null) {
                    schedulerProvider.runTaskForLocation(hologram.getLocation(), () -> {
                        npcHologram.holograms().remove(hologram);
                        hologram.disable();
                    });
                }
            }
        }
    }

    private void updateBetonHologram(final BetonHologram hologram) {
        values.values().stream()
                .filter(hologramWrapper -> hologramWrapper.holograms().contains(hologram))
                .forEach(hologramWrapper -> {
                    schedulerProvider.runTaskForLocation(hologram.getLocation(),
                            () -> hologramWrapper.initialiseContent(hologram));
                    HologramRunner.updateVisibility(hologramWrapper, schedulerProvider);
                });
    }

    /**
     * Update the holograms on external triggers.
     *
     * @param npc The npc to update or null if all holograms should be updated.
     */
    public void onExternalUpdate(@Nullable final Npc<?> npc) {
        if (npc == null) {
            npcHolograms.forEach(this::scheduleNpcHologramUpdate);
            return;
        }
        final Set<NpcIdentifier> ids = npcRegistry.getIdentifier(npc, null);
        if (ids.isEmpty()) {
            return;
        }
        final List<NpcHologram> list = npcHolograms.stream()
                .filter(npcHologram -> ids.stream().anyMatch(npcId -> npcHologram.npcHolograms().containsKey(npcId)))
                .toList();
        if (!list.isEmpty()) {
            schedulerProvider.runTask(() -> list.forEach(this::scheduleNpcHologramUpdate));
        }
    }

    /**
     * Link a list of NPC IDs to a list of holograms.
     *
     * @param npcHolograms the list of NPC IDs and their linked holograms
     * @param vector       The vector offset
     * @param follow       Whether the holograms should follow the NPC
     * @param holograms    The holograms
     */
    private record NpcHologram(Map<NpcIdentifier, Map<Object, BetonHologram>> npcHolograms,
                               List<BetonHologram> holograms,
                               Vector vector, boolean follow) {

    }
}
