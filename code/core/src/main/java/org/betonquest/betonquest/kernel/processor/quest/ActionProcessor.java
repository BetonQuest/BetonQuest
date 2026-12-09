package org.betonquest.betonquest.kernel.processor.quest;

import org.betonquest.betonquest.api.QuestException;
import org.betonquest.betonquest.api.identifier.ActionIdentifier;
import org.betonquest.betonquest.api.identifier.IdentifierFactory;
import org.betonquest.betonquest.api.logger.BetonQuestLogger;
import org.betonquest.betonquest.api.profile.OnlineProfile;
import org.betonquest.betonquest.api.profile.Profile;
import org.betonquest.betonquest.api.quest.action.NullableActionAdapter;
import org.betonquest.betonquest.api.service.action.ActionManager;
import org.betonquest.betonquest.api.service.condition.ConditionManager;
import org.betonquest.betonquest.api.service.instruction.Instructions;
import org.betonquest.betonquest.id.IdentifierUtil;
import org.betonquest.betonquest.kernel.processor.TypedQuestProcessor;
import org.betonquest.betonquest.kernel.processor.adapter.ActionAdapter;
import org.betonquest.betonquest.kernel.registry.quest.ActionTypeRegistry;
import org.betonquest.betonquest.kernel.scheduler.SchedulerProvider;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;

/**
 * Stores Actions and execute them.
 */
public class ActionProcessor extends TypedQuestProcessor<ActionIdentifier, ActionAdapter> implements ActionManager {

    /**
     * The scheduler provider to run sync tasks.
     */
    private final SchedulerProvider schedulerProvider;

    /**
     * Factory to create section actions for configuration sections.
     */
    private final SectionFactory<ActionIdentifier, ActionAdapter> sectionFactory;

    /**
     * Create a new Action Processor to store actions and execute them.
     *
     * @param log                     the custom logger for this class
     * @param actionIdentifierFactory the factory to create action identifiers
     * @param actionTypeRegistry      the available action types
     * @param schedulerProvider       the scheduler provider to run sync tasks
     * @param instructionApi          the instruction api
     * @param conditionManager        the condition manager instance
     */
    public ActionProcessor(final BetonQuestLogger log,
                           final IdentifierFactory<ActionIdentifier> actionIdentifierFactory,
                           final ActionTypeRegistry actionTypeRegistry, final SchedulerProvider schedulerProvider,
                           final Instructions instructionApi, final ConditionManager conditionManager) {
        super(log, actionTypeRegistry, actionIdentifierFactory, instructionApi, "Action", "actions");
        this.schedulerProvider = schedulerProvider;
        this.sectionFactory = identifier -> {
            final List<ActionIdentifier> identifiers = IdentifierUtil.subsectionIdentifiers(identifierFactory, identifier);
            final NullableActionAdapter adapter = new NullableActionAdapter(profile -> this.run(profile, identifiers));
            return new ActionAdapter(log, conditionManager, identifier, adapter, adapter, profile -> List.of());
        };
    }

    @Override
    @Nullable
    protected SectionFactory<ActionIdentifier, ActionAdapter> getSectionFactory() {
        return sectionFactory;
    }

    /**
     * Runs the given actions in order.
     * <p>
     * An action doing asynchronous work is not waited for on the thread owning its region. The boolean
     * result therefore only reflects work that is already complete: on the inline path this method
     * returns {@code true} while an asynchronous action is still pending, and the remaining actions run
     * in order from the composed continuation once it completes.
     */
    @Override
    public boolean run(@Nullable final Profile profile, final Collection<ActionIdentifier> actionIDS) {
        final Player player = getPlayer(profile);
        if (isCorrectThread(player)) {
            final CompletableFuture<Boolean> chain = runChain(profile, actionIDS);
            if (chain.isDone()) {
                return resolve(chain);
            }
            chain.whenComplete((result, throwable) -> {
                if (throwable != null) {
                    log.reportException(throwable);
                }
            });
            return true;
        }

        final List<ActionIdentifier> syncList = new ArrayList<>();
        final List<ActionIdentifier> asyncList = new ArrayList<>();
        actionIDS.forEach(id -> {
            final ActionAdapter adapter = values.get(id);
            final boolean syncAsync = adapter != null && adapter.isPrimaryThreadEnforced();
            (syncAsync ? syncList : asyncList).add(id);
        });

        final Callable<CompletableFuture<Boolean>> syncTask = () -> runChain(profile, syncList);
        final CompletableFuture<CompletableFuture<Boolean>> syncFuture = syncList.isEmpty()
                ? CompletableFuture.completedFuture(CompletableFuture.completedFuture(true))
                : (player == null ? schedulerProvider.callSync(syncTask) : schedulerProvider.callSyncForEntity(player, syncTask));
        final boolean asyncResult = asyncList.stream().map(actionID -> run(profile, actionID)).reduce(true, Boolean::logicalAnd);

        try {
            return asyncResult && syncFuture.get().get();
        } catch (final InterruptedException | ExecutionException e) {
            log.reportException(e);
            return true;
        }
    }

    private boolean resolve(final CompletableFuture<Boolean> chain) {
        try {
            return chain.get();
        } catch (final InterruptedException | ExecutionException e) {
            log.reportException(e);
            return true;
        }
    }

    private CompletableFuture<Boolean> runChain(@Nullable final Profile profile, final Collection<ActionIdentifier> actionIDS) {
        CompletableFuture<Boolean> chain = CompletableFuture.completedFuture(true);
        for (final ActionIdentifier actionID : actionIDS) {
            chain = chain.thenCompose(previous -> runAsync(profile, actionID).thenApply(current -> previous && current));
        }
        return chain;
    }

    private CompletableFuture<Boolean> runAsync(@Nullable final Profile profile, final ActionIdentifier actionID) {
        final ActionAdapter action = values.get(actionID);
        if (action == null) {
            log.warn(actionID.getPackage(), "Action '%s' is not defined.".formatted(actionID));
            return CompletableFuture.completedFuture(false);
        }
        if (profile == null) {
            log.debug(actionID.getPackage(), "Firing action '%s' player independent.".formatted(actionID));
        } else {
            log.debug(actionID.getPackage(), "Firing action '%s' for %s.".formatted(actionID, profile));
        }
        final Player player = getPlayer(profile);
        if (action.isPrimaryThreadEnforced() && !isCorrectThread(player)) {
            final Callable<CompletableFuture<Boolean>> callable = () -> callActionAsync(profile, actionID, action);
            final CompletableFuture<CompletableFuture<Boolean>> scheduled = player == null
                    ? schedulerProvider.callSync(callable)
                    : schedulerProvider.callSyncForEntity(player, callable);
            return scheduled.thenCompose(future -> future);
        }
        return callActionAsync(profile, actionID, action);
    }

    private CompletableFuture<Boolean> callActionAsync(@Nullable final Profile profile, final ActionIdentifier actionID,
                                                       final ActionAdapter action) {
        try {
            return action.fireAsync(profile);
        } catch (final QuestException e) {
            log.warn(actionID.getPackage(), "Error while firing '%s' action: %s".formatted(actionID, e.getMessage()), e);
            return CompletableFuture.completedFuture(true);
        }
    }

    @Override
    public boolean run(@Nullable final Profile profile, final ActionIdentifier actionID) {
        final ActionAdapter action = values.get(actionID);
        if (action == null) {
            log.warn(actionID.getPackage(), "Action '%s' is not defined.".formatted(actionID));
            return false;
        }
        if (profile == null) {
            log.debug(actionID.getPackage(), "Firing action '%s' player independent.".formatted(actionID));
        } else {
            log.debug(actionID.getPackage(), "Firing action '%s' for %s.".formatted(actionID, profile));
        }
        final Player player = getPlayer(profile);
        if (action.isPrimaryThreadEnforced() && !isCorrectThread(player)) {
            return callActionSync(profile, actionID, action, player);
        }
        return callAction(profile, actionID, action);
    }

    private boolean callActionSync(@Nullable final Profile profile, final ActionIdentifier actionID, final ActionAdapter action,
                                   @Nullable final Player player) {
        try {
            final Callable<Boolean> callable = () -> callAction(profile, actionID, action);
            return (player == null ? schedulerProvider.callSync(callable)
                    : schedulerProvider.callSyncForEntity(player, callable)).get();
        } catch (final InterruptedException | ExecutionException e) {
            log.reportException(actionID.getPackage(), e);
            return true;
        }
    }

    private boolean callAction(@Nullable final Profile profile, final ActionIdentifier actionID, final ActionAdapter action) {
        try {
            return action.fire(profile);
        } catch (final QuestException e) {
            log.warn(actionID.getPackage(), "Error while firing '%s' action: %s".formatted(actionID, e.getMessage()), e);
            return true;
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
