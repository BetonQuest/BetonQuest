package org.betonquest.betonquest.quest.condition.party;

import org.betonquest.betonquest.api.QuestException;
import org.betonquest.betonquest.api.identifier.ConditionIdentifier;
import org.betonquest.betonquest.api.instruction.Argument;
import org.betonquest.betonquest.api.profile.OnlineProfile;
import org.betonquest.betonquest.api.profile.Profile;
import org.betonquest.betonquest.api.profile.ProfileProvider;
import org.betonquest.betonquest.api.quest.condition.NullableCondition;
import org.betonquest.betonquest.api.service.condition.ConditionManager;
import org.betonquest.betonquest.kernel.scheduler.SchedulerProvider;
import org.betonquest.betonquest.util.Utils;
import org.bukkit.Location;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Set;
import java.util.stream.Stream;

/**
 * A condition that checks if a party meets certain conditions.
 */
public class PartyCondition implements NullableCondition {

    /**
     * The location to check for party members.
     */
    private final Argument<Location> location;

    /**
     * The range to check for party members.
     */
    private final Argument<Number> range;

    /**
     * The conditions to check for to be a party member.
     */
    private final Argument<List<ConditionIdentifier>> conditions;

    /**
     * The conditions that everyone in the party must meet.
     */
    private final Argument<List<ConditionIdentifier>> everyone;

    /**
     * The conditions that at least one party member must meet.
     */
    private final Argument<List<ConditionIdentifier>> anyone;

    /**
     * The minimum number of party members.
     */
    @Nullable
    private final Argument<Number> count;

    /**
     * The condition manager.
     */
    private final ConditionManager conditionManager;

    /**
     * The profile provider instance.
     */
    private final ProfileProvider profileProvider;

    /**
     * The scheduler provider to determine the current thread.
     */
    @SuppressWarnings("PMD.UnusedPrivateField")
    private final SchedulerProvider schedulerProvider;

    /**
     * Create a new party condition.
     *
     * @param location          the location to check for party members
     * @param range             the range to check for party members
     * @param conditions        the conditions to check for to be a party member
     * @param everyone          the conditions that everyone in the party must meet
     * @param anyone            the conditions that at least one party member must meet
     * @param count             the minimum number of party members
     * @param conditionManager  the condition manager
     * @param profileProvider   the profile provider instance
     * @param schedulerProvider the scheduler provider to determine the current thread
     */
    public PartyCondition(final Argument<Location> location, final Argument<Number> range,
                          final Argument<List<ConditionIdentifier>> conditions, final Argument<List<ConditionIdentifier>> everyone,
                          final Argument<List<ConditionIdentifier>> anyone, @Nullable final Argument<Number> count,
                          final ConditionManager conditionManager, final ProfileProvider profileProvider,
                          final SchedulerProvider schedulerProvider) {
        this.location = location;
        this.range = range;
        this.conditions = conditions;
        this.everyone = everyone;
        this.anyone = anyone;
        this.count = count;
        this.conditionManager = conditionManager;
        this.profileProvider = profileProvider;
        this.schedulerProvider = schedulerProvider;
    }

    @Override
    public boolean check(@Nullable final Profile profile) throws QuestException {
        final Set<OnlineProfile> partyMembers = Utils.getParty(conditionManager, profileProvider.getOnlineProfiles(),
                location.getValue(profile), range.getValue(profile).doubleValue(), conditions.getValue(profile)).keySet();

        final int pCount = count == null ? 0 : count.getValue(profile).intValue();
        if (pCount > 0 && partyMembers.size() < pCount) {
            return false;
        }

        return meetEveryoneConditions(everyone.getValue(profile), partyMembers) && meetAnyoneConditions(anyone.getValue(profile), partyMembers);
    }

    private boolean meetEveryoneConditions(final List<ConditionIdentifier> conditions, final Set<OnlineProfile> partyMembers) {
        final Stream<OnlineProfile> everyoneStream = partyMembers.stream();
        return everyoneStream.allMatch(member -> conditionManager.testAll(member, conditions));
    }

    private boolean meetAnyoneConditions(final List<ConditionIdentifier> conditions, final Set<OnlineProfile> partyMembers) {
        final Stream<ConditionIdentifier> anyoneStream = conditions.stream();
        return anyoneStream.allMatch(condition -> {
            final Stream<OnlineProfile> memberStream = partyMembers.stream();
            return memberStream.anyMatch(member -> conditionManager.test(member, condition));
        });
    }
}
