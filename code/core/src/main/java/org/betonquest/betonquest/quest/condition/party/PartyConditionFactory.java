package org.betonquest.betonquest.quest.condition.party;

import org.betonquest.betonquest.api.QuestException;
import org.betonquest.betonquest.api.identifier.ConditionIdentifier;
import org.betonquest.betonquest.api.instruction.Argument;
import org.betonquest.betonquest.api.instruction.Instruction;
import org.betonquest.betonquest.api.profile.ProfileProvider;
import org.betonquest.betonquest.api.quest.condition.NullableConditionAdapter;
import org.betonquest.betonquest.api.quest.condition.PlayerCondition;
import org.betonquest.betonquest.api.quest.condition.PlayerConditionFactory;
import org.betonquest.betonquest.api.quest.condition.PlayerlessCondition;
import org.betonquest.betonquest.api.quest.condition.PlayerlessConditionFactory;
import org.betonquest.betonquest.api.service.condition.ConditionManager;
import org.betonquest.betonquest.kernel.scheduler.SchedulerProvider;
import org.betonquest.betonquest.lib.instruction.argument.DefaultArguments;
import org.betonquest.betonquest.quest.condition.ThrowExceptionPlayerlessCondition;
import org.bukkit.Location;

import java.util.Collections;
import java.util.List;

/**
 * Factory to create party conditions from {@link Instruction}s.
 */
public class PartyConditionFactory implements PlayerConditionFactory, PlayerlessConditionFactory {

    /**
     * The profile provider instance.
     */
    private final ProfileProvider profileProvider;

    /**
     * The condition manager.
     */
    private final ConditionManager conditionManager;

    /**
     * The scheduler provider to determine the current thread.
     */
    private final SchedulerProvider schedulerProvider;

    /**
     * Create the party condition factory.
     *
     * @param conditionManager  the condition manager
     * @param profileProvider   the profile provider instance
     * @param schedulerProvider the scheduler provider to determine the current thread
     */
    public PartyConditionFactory(final ConditionManager conditionManager, final ProfileProvider profileProvider,
                                 final SchedulerProvider schedulerProvider) {
        this.conditionManager = conditionManager;
        this.profileProvider = profileProvider;
        this.schedulerProvider = schedulerProvider;
    }

    @Override
    public PlayerCondition parsePlayer(final Instruction instruction) throws QuestException {
        final Argument<Location> location = instruction.location().get("location").orElse(DefaultArguments.PLAYER_LOCATION);
        return new NullableConditionAdapter(parse(instruction, location));
    }

    @Override
    public PlayerlessCondition parsePlayerless(final Instruction instruction) throws QuestException {
        final Argument<Location> location = instruction.location().get("location").orElse(null);
        if (location == null) {
            return new ThrowExceptionPlayerlessCondition("Condition requires a 'location' argument.");
        }
        return new NullableConditionAdapter(parse(instruction, location));
    }

    private PartyCondition parse(final Instruction instruction, final Argument<Location> location) throws QuestException {
        final Argument<Number> range = instruction.number().get();
        final Argument<List<ConditionIdentifier>> conditions = instruction.identifier(ConditionIdentifier.class).list().get();
        final Argument<List<ConditionIdentifier>> everyone = instruction.identifier(ConditionIdentifier.class)
                .list().get("every", Collections.emptyList());
        final Argument<List<ConditionIdentifier>> anyone = instruction.identifier(ConditionIdentifier.class)
                .list().get("any", Collections.emptyList());
        final Argument<Number> count = instruction.number().get("count").orElse(null);
        return new PartyCondition(location, range, conditions, everyone, anyone, count, conditionManager, profileProvider, schedulerProvider);
    }
}
