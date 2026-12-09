package org.betonquest.betonquest.compatibility.effectlib;

import de.slikey.effectlib.EffectManager;
import org.betonquest.betonquest.api.QuestException;
import org.betonquest.betonquest.api.identifier.ConditionIdentifier;
import org.betonquest.betonquest.api.identifier.IdentifierFactory;
import org.betonquest.betonquest.api.identifier.NpcIdentifier;
import org.betonquest.betonquest.api.instruction.Argument;
import org.betonquest.betonquest.api.instruction.section.SectionInstruction;
import org.betonquest.betonquest.api.logger.BetonQuestLogger;
import org.betonquest.betonquest.api.logger.BetonQuestLoggerFactory;
import org.betonquest.betonquest.api.profile.ProfileProvider;
import org.betonquest.betonquest.api.service.condition.ConditionManager;
import org.betonquest.betonquest.api.service.instruction.Instructions;
import org.betonquest.betonquest.api.service.npc.NpcManager;
import org.betonquest.betonquest.compatibility.effectlib.identifier.ParticleIdentifier;
import org.betonquest.betonquest.kernel.processor.SectionProcessor;
import org.betonquest.betonquest.kernel.scheduler.SchedulerProvider;
import org.bukkit.Location;

import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * Displays a particle effect at the location of an NPC or a list of locations.
 */
public class EffectLibParticleManager extends SectionProcessor<ParticleIdentifier, EffectLibRunnable> {

    /**
     * The {@link BetonQuestLoggerFactory} to use for creating {@link BetonQuestLogger} instances.
     */
    private final BetonQuestLoggerFactory loggerFactory;

    /**
     * The profile provider instance.
     */
    private final ProfileProvider profileProvider;

    /**
     * The npc manager instance to pass down to the {@link EffectLibRunnable}.
     */
    private final NpcManager npcManager;

    /**
     * The condition manager instance to pass down to the {@link EffectLibRunnable}.
     */
    private final ConditionManager conditionManager;

    /**
     * Effect Manager starting and controlling particles.
     */
    private final EffectManager manager;

    /**
     * Scheduler to start the effect tasks on.
     */
    private final SchedulerProvider schedulerProvider;

    /**
     * Loads the particle configuration and starts the effects.
     *
     * @param log               the custom logger for this class
     * @param loggerFactory     the logger factory to create new custom loggers
     * @param profileProvider   the profile provider instance
     * @param instructionApi    the instruction api to use
     * @param identifierFactory the identifier factory
     * @param npcManager        the npc manager instance
     * @param conditionManager  the condition manager instance
     * @param manager           the effect manager starting and controlling particles
     * @param schedulerProvider the scheduler to start the effect tasks with
     */
    public EffectLibParticleManager(final BetonQuestLogger log, final BetonQuestLoggerFactory loggerFactory,
                                    final ProfileProvider profileProvider, final Instructions instructionApi,
                                    final IdentifierFactory<ParticleIdentifier> identifierFactory,
                                    final NpcManager npcManager, final ConditionManager conditionManager,
                                    final EffectManager manager, final SchedulerProvider schedulerProvider) {
        super(log, instructionApi, identifierFactory, "Effect", "effectlib");
        this.loggerFactory = loggerFactory;
        this.profileProvider = profileProvider;
        this.npcManager = npcManager;
        this.conditionManager = conditionManager;
        this.manager = manager;
        this.schedulerProvider = schedulerProvider;
    }

    @Override
    protected Map.Entry<ParticleIdentifier, EffectLibRunnable> loadSection(final String sectionName, final SectionInstruction instruction) throws QuestException {
        final Argument<String> effectClass = instruction.read().value("class").string().get();
        final Argument<Number> interval = instruction.read().value("interval").number().atLeast(1).getOptional(100);
        final Argument<Number> checkInterval = instruction.read().value("checkinterval").number().atLeast(1).getOptional(100);
        final Argument<List<Location>> locations = instruction.read().value("locations").location().list().getOptional(Collections.emptyList());
        final Argument<List<NpcIdentifier>> npcs = instruction.read().value("npcs")
                .identifier(NpcIdentifier.class).list().getOptional(Collections.emptyList());
        final Argument<List<ConditionIdentifier>> conditions = instruction.read().value("conditions")
                .identifier(ConditionIdentifier.class).list().getOptional(Collections.emptyList());

        final EffectConfiguration configuration = new EffectConfiguration(effectClass, locations, npcs, conditions, instruction.getSection(), checkInterval);
        final EffectLibRunnable libRunnable = new EffectLibRunnable(loggerFactory.create(EffectLibRunnable.class),
                profileProvider, manager, configuration, npcManager, conditionManager);
        libRunnable.start(schedulerProvider, 1, interval.getValue(null).intValue());

        return Map.entry(getIdentifier(instruction.getPackage(), sectionName), libRunnable);
    }

    @Override
    public void clear() {
        for (final EffectLibRunnable activeParticle : values.values()) {
            activeParticle.cancel();
        }
        super.clear();
    }
}
