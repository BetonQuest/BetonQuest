package org.betonquest.betonquest.kernel.processor.quest;

import org.betonquest.betonquest.api.QuestException;
import org.betonquest.betonquest.api.identifier.ConditionIdentifier;
import org.betonquest.betonquest.api.identifier.IdentifierFactory;
import org.betonquest.betonquest.api.logger.BetonQuestLogger;
import org.betonquest.betonquest.api.profile.OnlineProfile;
import org.betonquest.betonquest.api.profile.Profile;
import org.betonquest.betonquest.api.quest.condition.NullableConditionAdapter;
import org.betonquest.betonquest.api.service.condition.ConditionManager;
import org.betonquest.betonquest.api.service.condition.TestStrategy;
import org.betonquest.betonquest.api.service.instruction.Instructions;
import org.betonquest.betonquest.id.IdentifierUtil;
import org.betonquest.betonquest.kernel.processor.TypedQuestProcessor;
import org.betonquest.betonquest.kernel.processor.adapter.ConditionAdapter;
import org.betonquest.betonquest.kernel.registry.quest.ConditionTypeRegistry;
import org.betonquest.betonquest.kernel.scheduler.SchedulerProvider;
import org.betonquest.betonquest.quest.condition.logik.ConjunctionCondition;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.Callable;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Future;
import java.util.function.Function;
import java.util.stream.Stream;

/**
 * Does the logic around Conditions.
 */
@SuppressWarnings("PMD.CouplingBetweenObjects")
public class ConditionProcessor extends TypedQuestProcessor<ConditionIdentifier, ConditionAdapter> implements ConditionManager {

    /**
     * The scheduler provider to run sync tasks.
     */
    private final SchedulerProvider schedulerProvider;

    /**
     * Factory to create section conditions for configuration sections.
     */
    private final SectionFactory<ConditionIdentifier, ConditionAdapter> sectionFactory;

    /**
     * Create a new Condition Processor to store Conditions and checks them.
     *
     * @param log                        the custom logger for this class
     * @param conditionTypeRegistry      the available condition types
     * @param schedulerProvider          the scheduler provider to run sync tasks
     * @param conditionIdentifierFactory the factory to create condition identifiers
     * @param instructionApi             the instruction api
     */
    public ConditionProcessor(final BetonQuestLogger log,
                              final ConditionTypeRegistry conditionTypeRegistry, final SchedulerProvider schedulerProvider,
                              final IdentifierFactory<ConditionIdentifier> conditionIdentifierFactory,
                              final Instructions instructionApi) {
        super(log, conditionTypeRegistry, conditionIdentifierFactory, instructionApi, "Condition", "conditions");
        this.schedulerProvider = schedulerProvider;
        this.sectionFactory = identifier -> {
            final List<ConditionIdentifier> identifiers = IdentifierUtil.subsectionIdentifiers(identifierFactory, identifier);
            final NullableConditionAdapter adapter = new NullableConditionAdapter(new ConjunctionCondition(profile -> identifiers, this));
            return new ConditionAdapter(identifier.getPackage(), adapter, adapter);
        };
    }

    @Override
    @Nullable
    protected SectionFactory<ConditionIdentifier, ConditionAdapter> getSectionFactory() {
        return sectionFactory;
    }

    /**
     * Checks if the conditions described by conditionID are met.
     *
     * @param profile      the {@link Profile} of the player which should be checked
     * @param conditionIDs IDs of the conditions to check
     * @param matchAll     true if all conditions have to be met, false if only one condition has to be met
     * @return if all conditions are met
     */
    public boolean checks(@Nullable final Profile profile, final Collection<ConditionIdentifier> conditionIDs, final boolean matchAll) {
        final Function<Stream<ConditionIdentifier>, Boolean> allOrAnyMatch = matchAll
                ? stream -> stream.allMatch(id -> test(profile, id))
                : stream -> stream.anyMatch(id -> test(profile, id));
        final Player player = getPlayer(profile);

        if (isCorrectThread(player)) {
            return allOrAnyMatch.apply(conditionIDs.stream());
        }

        final List<ConditionIdentifier> syncList = new ArrayList<>();
        final List<ConditionIdentifier> asyncList = new ArrayList<>();
        conditionIDs.forEach(id -> {
            final ConditionAdapter adapter = values.get(id);
            final boolean syncAsync = adapter != null && adapter.isPrimaryThreadEnforced();
            (syncAsync ? syncList : asyncList).add(id);
        });

        final Callable<Boolean> syncTask = () -> allOrAnyMatch.apply(syncList.stream());
        final Future<Boolean> syncFuture = syncList.isEmpty() ? CompletableFuture.completedFuture(matchAll)
                : (player == null ? schedulerProvider.callSync(syncTask) : schedulerProvider.callSyncForEntity(player, syncTask));
        final boolean asyncResult = allOrAnyMatch.apply(asyncList.stream());

        try {
            return matchAll ? asyncResult && syncFuture.get() : asyncResult || syncFuture.get();
        } catch (final InterruptedException | ExecutionException e) {
            log.reportException(e);
            return false;
        }
    }

    @Override
    public boolean testAll(@Nullable final Profile profile, final Collection<ConditionIdentifier> conditionIdentifiers) {
        return checks(profile, conditionIdentifiers, true);
    }

    @Override
    public boolean testAny(@Nullable final Profile profile, final Collection<ConditionIdentifier> conditionIdentifiers) {
        return checks(profile, conditionIdentifiers, false);
    }

    @Override
    public boolean test(@Nullable final Profile profile, final ConditionIdentifier conditionID) {
        final ConditionAdapter condition = values.get(conditionID);
        if (condition == null) {
            log.warn(conditionID.getPackage(), "The condition '%s' is not defined!".formatted(conditionID));
            return false;
        }
        if (profile == null && !condition.allowsPlayerless()) {
            log.warn(conditionID.getPackage(),
                    "Cannot check player-dependent condition '%s' without a player, returning false.".formatted(conditionID));
            return false;
        }
        final Player player = getPlayer(profile);
        if (condition.isPrimaryThreadEnforced() && !isCorrectThread(player)) {
            return checkOutcomeSync(profile, conditionID, condition, player);
        }
        return checkOutcome(profile, conditionID, condition);
    }

    private boolean checkOutcomeSync(@Nullable final Profile profile, final ConditionIdentifier conditionID, final ConditionAdapter condition,
                                     @Nullable final Player player) {
        try {
            final Callable<Boolean> callable = () -> checkOutcome(profile, conditionID, condition);
            return (player == null ? schedulerProvider.callSync(callable)
                    : schedulerProvider.callSyncForEntity(player, callable)).get();
        } catch (final InterruptedException | ExecutionException e) {
            log.reportException(conditionID.getPackage(), e);
            return false;
        }
    }

    private boolean checkOutcome(@Nullable final Profile profile, final ConditionIdentifier conditionID, final ConditionAdapter condition) {
        final boolean outcome;
        try {
            outcome = condition.check(profile);
        } catch (final QuestException e) {
            log.warn(conditionID.getPackage(), "Error while checking '%s' condition: %s".formatted(conditionID, e.getMessage()), e);
            return false;
        }
        final boolean isMet = outcome != conditionID.isInverted();
        log.debug(conditionID.getPackage(),
                "%s: %s condition '%s' for %s.".formatted(isMet ? "TRUE" : "FALSE",
                        conditionID.isInverted() ? "inverted" : "", conditionID, profile));
        return isMet;
    }

    @Override
    public boolean test(@Nullable final Profile profile, final Collection<ConditionIdentifier> conditionIdentifiers,
                        final TestStrategy testStrategy) {
        final Map<ConditionIdentifier, ConditionAdapter> sync = new HashMap<>();
        final Map<ConditionIdentifier, ConditionAdapter> async = new HashMap<>();
        for (final ConditionIdentifier identifier : conditionIdentifiers) {
            final ConditionAdapter adapter = values.get(identifier);
            if (adapter == null) {
                log.warn(identifier.getPackage(), "The condition '%s' is not defined!".formatted(identifier));
                return false;
            }
            (adapter.isPrimaryThreadEnforced() ? sync : async).put(identifier, adapter);
        }
        final Player player = getPlayer(profile);
        if (isCorrectThread(player)) {
            sync.putAll(async);
            return testStrategy(profile, sync, testStrategy, 0).result().orElse(false);
        }
        final Callable<Result> syncTask = () -> testStrategy(profile, sync, testStrategy, async.size());
        final Future<Result> syncFuture = sync.isEmpty() ? CompletableFuture.completedFuture(new Result(Optional.empty()))
                : (player == null ? schedulerProvider.callSync(syncTask) : schedulerProvider.callSyncForEntity(player, syncTask));
        final Result asyncResult = testStrategy(profile, async, testStrategy, sync.size());

        if (asyncResult.result().isPresent()) {
            return asyncResult.result().get();
        }
        try {
            final Result futureResult = syncFuture.get();
            return futureResult.result().orElseGet(() -> testStrategy.getResult(futureResult.positive() + asyncResult.positive(),
                    futureResult.negative() + futureResult.negative(), 0).orElse(false));
        } catch (final InterruptedException | ExecutionException e) {
            log.reportException(e);
            return false;
        }
    }

    private Result testStrategy(@Nullable final Profile profile, final Map<ConditionIdentifier, ConditionAdapter> conditions,
                                final TestStrategy testStrategy, final int additionalUnresolved) {
        int positive = 0;
        int negative = 0;
        int remaining = conditions.size() + additionalUnresolved;
        for (final Map.Entry<ConditionIdentifier, ConditionAdapter> entry : conditions.entrySet()) {
            final ConditionAdapter adapter = entry.getValue();
            if (checkOutcome(profile, entry.getKey(), adapter)) {
                positive++;
            } else {
                negative++;
            }
            remaining--;
            final Optional<Boolean> result = testStrategy.getResult(positive, negative, remaining);
            if (result.isPresent()) {
                return new Result(result);
            }
        }
        return new Result(positive, negative, testStrategy.getResult(positive, negative, remaining));
    }

    /**
     * Part result of a strategy test.
     *
     * @param positive the positive tested conditions
     * @param negative the negative tested conditions
     * @param result   the result of the test, if determined
     */
    private record Result(int positive, int negative, Optional<Boolean> result) {

        private Result(final Optional<Boolean> result) {
            this(0, 0, result);
        }
    }

    @Nullable
    private static Player getPlayer(@Nullable final Profile profile) {
        return profile == null ? null : profile.getOnlineProfile().map(OnlineProfile::getPlayer).orElse(null);
    }

    private boolean isCorrectThread(@Nullable final Player player) {
        return player == null ? schedulerProvider.isPrimaryThread() : schedulerProvider.isOwnedByCurrentRegion(player);
    }
}
