package org.betonquest.betonquest.compatibility.mythicmobs.action;

import io.lumine.mythic.api.mobs.MythicMob;
import org.betonquest.betonquest.api.QuestException;
import org.betonquest.betonquest.api.instruction.Argument;
import org.betonquest.betonquest.api.instruction.FlagArgument;
import org.betonquest.betonquest.api.instruction.Instruction;
import org.betonquest.betonquest.api.quest.action.OnlineActionAdapter;
import org.betonquest.betonquest.api.quest.action.PlayerAction;
import org.betonquest.betonquest.api.quest.action.PlayerActionFactory;
import org.betonquest.betonquest.api.quest.action.PlayerlessAction;
import org.betonquest.betonquest.api.quest.action.PlayerlessActionFactory;
import org.betonquest.betonquest.compatibility.mythicmobs.MythicHider;
import org.betonquest.betonquest.compatibility.mythicmobs.MythicMobDoubleParser;
import org.betonquest.betonquest.kernel.scheduler.SchedulerProvider;
import org.bukkit.Location;

import java.util.Map;
import java.util.Optional;

/**
 * Factory to create {@link MythicSpawnMobAction}s from {@link Instruction}s.
 */
public class MythicSpawnMobActionFactory implements PlayerActionFactory, PlayerlessActionFactory {

    /**
     * Scheduler to schedule the visibility and target updates with.
     */
    private final SchedulerProvider schedulerProvider;

    /**
     * Mythic Hider instance.
     */
    private final MythicHider mythicHider;

    /**
     *
     * Parses valid {@link MythicMob} from string.
     */
    private final MythicMobDoubleParser mythicMobParser;

    /**
     * Create a new factory for {@link MythicSpawnMobAction}s.
     *
     * @param mythicMobParser   the parser for the mob type
     * @param schedulerProvider the scheduler to schedule the visibility and target updates with
     * @param mythicHider       the mythic hider instance for the spawned mobs
     */
    public MythicSpawnMobActionFactory(final MythicMobDoubleParser mythicMobParser,
                                       final SchedulerProvider schedulerProvider, final MythicHider mythicHider) {
        this.mythicMobParser = mythicMobParser;
        this.schedulerProvider = schedulerProvider;
        this.mythicHider = mythicHider;
    }

    @Override
    public PlayerAction parsePlayer(final Instruction instruction) throws QuestException {
        final Argument<Location> loc = instruction.location().get();
        final Argument<Map.Entry<MythicMob, Double>> mobLevel = instruction.parse(mythicMobParser).get();
        final Argument<Number> amount = instruction.number().get();
        final FlagArgument<MythicHider> privateMob = instruction.bool().map(val -> val ? mythicHider : null).getFlag("private", mythicHider);
        final FlagArgument<Boolean> targetPlayer = instruction.bool().getFlag("target", true);
        final Argument<String> marked = instruction.packageIdentifier().get("marked").orElse(null);
        return new OnlineActionAdapter(new MythicSpawnMobAction(schedulerProvider, loc, mobLevel, amount, privateMob,
                targetPlayer, marked));
    }

    @Override
    public PlayerlessAction parsePlayerless(final Instruction instruction) throws QuestException {
        final Argument<Location> loc = instruction.location().get();
        final Argument<Map.Entry<MythicMob, Double>> mobLevel = instruction.parse(mythicMobParser).get();
        final Argument<Number> amount = instruction.number().get();
        final Argument<String> marked = instruction.packageIdentifier().get("marked").orElse(null);
        return new MythicSpawnMobAction(schedulerProvider, loc, mobLevel, amount, profile -> Optional.empty(),
                profile -> Optional.empty(), marked);
    }
}
