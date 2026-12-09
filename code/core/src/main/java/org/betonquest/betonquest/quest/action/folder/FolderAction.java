package org.betonquest.betonquest.quest.action.folder;

import org.betonquest.betonquest.api.QuestException;
import org.betonquest.betonquest.api.identifier.ActionIdentifier;
import org.betonquest.betonquest.api.identifier.ConditionIdentifier;
import org.betonquest.betonquest.api.instruction.Argument;
import org.betonquest.betonquest.api.instruction.FlagArgument;
import org.betonquest.betonquest.api.logger.BetonQuestLogger;
import org.betonquest.betonquest.api.profile.OnlineProfile;
import org.betonquest.betonquest.api.profile.Profile;
import org.betonquest.betonquest.api.quest.action.NullableAction;
import org.betonquest.betonquest.api.scheduler.ScheduledTaskHandle;
import org.betonquest.betonquest.api.service.action.ActionManager;
import org.betonquest.betonquest.api.service.condition.ConditionManager;
import org.betonquest.betonquest.lib.argument.type.TimeUnit;
import org.betonquest.betonquest.kernel.scheduler.SchedulerProvider;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.PluginManager;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Deque;
import java.util.LinkedList;
import java.util.List;
import java.util.Optional;
import java.util.Random;
import java.util.concurrent.atomic.AtomicReference;

/**
 * The folder action is a collection of other actions that can be run after a delay and with a periode between the action.
 * The actions can be randomly chosen to run or not.
 */
@SuppressWarnings("PMD.CouplingBetweenObjects")
public class FolderAction implements NullableAction {

    /**
     * The plugin instance used to register the quit listener.
     */
    private final Plugin plugin;

    /**
     * The scheduler provider to schedule the actions with.
     */
    private final SchedulerProvider schedulerProvider;

    /**
     * Custom {@link BetonQuestLogger} instance for this class.
     */
    private final BetonQuestLogger log;

    /**
     * The plugin manager to register the quit listener.
     */
    private final PluginManager pluginManager;

    /**
     * The action manager.
     */
    private final ActionManager actionManager;

    /**
     * The condition manager.
     */
    private final ConditionManager conditionManager;

    /**
     * Random generator used to choose actions to run.
     */
    private final Random randomGenerator;

    /**
     * The delay to apply before running the actions.
     */
    @Nullable
    private final Argument<Number> delay;

    /**
     * The delay to apply between each action.
     */
    @Nullable
    private final Argument<Number> period;

    /**
     * The number of actions to run.
     */
    @Nullable
    private final Argument<Number> random;

    /**
     * The actions to run.
     */
    private final Argument<List<ActionIdentifier>> actions;

    /**
     * The time unit to use for the delay and period.
     */
    private final Argument<TimeUnit> timeUnit;

    /**
     * Whether the action should be canceled on logout.
     */
    private final FlagArgument<Boolean> cancelOnLogout;

    /**
     * Conditions to check if the action should be canceled.
     */
    private final Argument<List<ConditionIdentifier>> cancelConditions;

    /**
     * Create a folder action with the given parameters.
     *
     * @param plugin            the plugin instance used to register the quit listener
     * @param schedulerProvider the scheduler provider to schedule the actions with
     * @param log               custom logger for this class
     * @param pluginManager     the plugin manager to register the quit listener
     * @param actionManager     the action manager
     * @param conditionManager  the condition manager
     * @param actions           actions to run
     * @param randomGenerator   the random instance to use
     * @param delay             delay to apply before running the actions
     * @param period            delay to apply between each action
     * @param random            number of actions to run
     * @param timeUnit          time unit to use for the delay and period
     * @param cancelOnLogout    whether the action should be canceled on logout
     * @param cancelConditions  conditions to check if the action should be canceled
     */
    @SuppressWarnings("PMD.ExcessiveParameterList")
    public FolderAction(final Plugin plugin, final SchedulerProvider schedulerProvider, final BetonQuestLogger log,
                        final PluginManager pluginManager, final ActionManager actionManager, final ConditionManager conditionManager,
                        final Argument<List<ActionIdentifier>> actions, final Random randomGenerator,
                        @Nullable final Argument<Number> delay, @Nullable final Argument<Number> period,
                        @Nullable final Argument<Number> random, final Argument<TimeUnit> timeUnit,
                        final FlagArgument<Boolean> cancelOnLogout, final Argument<List<ConditionIdentifier>> cancelConditions) {
        this.plugin = plugin;
        this.schedulerProvider = schedulerProvider;
        this.log = log;
        this.pluginManager = pluginManager;
        this.actionManager = actionManager;
        this.conditionManager = conditionManager;
        this.randomGenerator = randomGenerator;
        this.delay = delay;
        this.period = period;
        this.random = random;
        this.actions = actions;
        this.timeUnit = timeUnit;
        this.cancelOnLogout = cancelOnLogout;
        this.cancelConditions = cancelConditions;
    }

    private boolean checkCancelConditions(@Nullable final Profile profile) {
        try {
            final List<ConditionIdentifier> resolvedCancelConditions = cancelConditions.getValue(profile);
            return !resolvedCancelConditions.isEmpty() && conditionManager.testAll(profile, resolvedCancelConditions);
        } catch (final QuestException e) {
            log.warn("Exception while checking cancel conditions: %s".formatted(e.getMessage()), e);
            return false;
        }
    }

    private void executeAllActions(@Nullable final Profile profile, final Deque<ActionIdentifier> chosenList) {
        for (final ActionIdentifier action : chosenList) {
            if (checkCancelConditions(profile)) {
                return;
            }
            actionManager.run(profile, action);
        }
    }

    @Override
    public void execute(@Nullable final Profile profile) throws QuestException {
        final Deque<ActionIdentifier> chosenList = getActionOrder(profile);
        final TimeUnit timeUnit = this.timeUnit.getValue(profile);
        final long delayTicks = delay == null ? 0 : timeUnit.getTicks(delay.getValue(profile).longValue());
        final long periodTicks = period == null ? 0 : timeUnit.getTicks(period.getValue(profile).longValue());
        if (delayTicks == 0 && periodTicks == 0) {
            executeAllActions(profile, chosenList);
        } else if (periodTicks == 0) {
            handleDelayNoPeriod(profile, chosenList, delayTicks);
        } else {
            handleDelayPeriod(profile, delayTicks, chosenList, periodTicks);
        }
    }

    private void handleDelayPeriod(@Nullable final Profile profile, final long delayTicks, final Deque<ActionIdentifier> chosenList,
                                   final long periodTicks) throws QuestException {
        if (delayTicks == 0 && !chosenList.isEmpty()) {
            final ActionIdentifier action = chosenList.removeFirst();
            if (checkCancelConditions(profile)) {
                return;
            }
            actionManager.run(profile, action);
        }
        if (!chosenList.isEmpty()) {
            final FolderActionCanceler actionCanceler = createFolderActionCanceler(profile);
            final AtomicReference<ScheduledTaskHandle> handle = new AtomicReference<>();
            handle.set(callSameSyncAsyncContext(profile, () -> {
                final ActionIdentifier action = chosenList.pollFirst();
                if (actionCanceler.isCancelled() || action == null || checkCancelConditions(profile)) {
                    actionCanceler.destroy();
                    handle.get().cancel();
                    return;
                }
                actionManager.run(profile, action);
            }, delayTicks == 0 ? periodTicks : delayTicks, periodTicks));
        }
    }

    private void handleDelayNoPeriod(@Nullable final Profile profile, final Deque<ActionIdentifier> chosenList, final long delayTicks) throws QuestException {
        final FolderActionCanceler actionCanceler = createFolderActionCanceler(profile);
        callSameSyncAsyncContext(profile, () -> {
            actionCanceler.destroy();
            if (actionCanceler.isCancelled()) {
                return;
            }
            executeAllActions(profile, chosenList);
        }, delayTicks, -1);
    }

    private Deque<ActionIdentifier> getActionOrder(@Nullable final Profile profile) throws QuestException {
        final Deque<ActionIdentifier> chosenList = new LinkedList<>();
        final int randomInt = random == null ? 0 : random.getValue(profile).intValue();
        final List<ActionIdentifier> resolvedActions = actions.getValue(profile);
        if (randomInt > 0 && randomInt <= resolvedActions.size()) {
            final List<ActionIdentifier> actionsList = new ArrayList<>(resolvedActions);
            for (int i = randomInt; i > 0; i--) {
                final int chosen = randomGenerator.nextInt(actionsList.size());
                chosenList.add(actionsList.remove(chosen));
            }
        } else {
            chosenList.addAll(resolvedActions);
        }
        return chosenList;
    }

    private FolderActionCanceler createFolderActionCanceler(@Nullable final Profile profile) throws QuestException {
        if (cancelOnLogout.getValue(null).orElse(false) && profile != null) {
            return new QuitListener(plugin, log, pluginManager, profile);
        }
        return () -> false;
    }

    private ScheduledTaskHandle callSameSyncAsyncContext(@Nullable final Profile profile, final Runnable task,
                                                         final long delay, final long period) {
        final Optional<Player> player = profile == null ? Optional.empty() : profile.getOnlineProfile().map(OnlineProfile::getPlayer);
        if (player.isPresent()) {
            if (period == -1) {
                return schedulerProvider.runTaskForEntity(player.get(), task, () -> { }, delay);
            }
            return schedulerProvider.runTaskTimerForEntity(player.get(), task, () -> { }, delay, period);
        }
        if (schedulerProvider.isPrimaryThread()) {
            if (period == -1) {
                return schedulerProvider.runTaskLater(task, delay);
            }
            return schedulerProvider.runTaskTimer(task, delay, period);
        }
        if (period == -1) {
            return schedulerProvider.runTaskLaterAsync(task, delay);
        }
        return schedulerProvider.runTaskTimerAsync(task, delay, period);
    }

    /**
     * Interface to check if an execution of a folder action is cancelled.
     */
    @FunctionalInterface
    private interface FolderActionCanceler {

        /**
         * Whether the execution of the folder action should be cancelled.
         *
         * @return true if the action needs to be cancelled; false otherwise
         */
        boolean isCancelled();

        /**
         * Clean up any resources used by the canceler if necessary.
         */
        default void destroy() {
            // Empty
        }
    }

    /**
     * Registers the quit listener if the action should be cancelled on logout.
     */
    public static final class QuitListener implements FolderActionCanceler, Listener {

        /**
         * Custom {@link BetonQuestLogger} instance for this class.
         */
        private final BetonQuestLogger log;

        /**
         * The profile of the player to check for.
         */
        private final Profile profile;

        /**
         * Whether the action is cancelled.
         */
        private boolean cancelled;

        /**
         * Create a quit listener for the given profile's player.
         *
         * @param plugin        the plugin instance
         * @param log           custom logger for this class
         * @param pluginManager the plugin manager to register the quit listener
         * @param profile       profile to check for
         */
        private QuitListener(final Plugin plugin, final BetonQuestLogger log, final PluginManager pluginManager,
                             final Profile profile) {
            this.log = log;
            this.profile = profile;
            pluginManager.registerEvents(this, plugin);
        }

        /**
         * Handle quit events to check if an execution of the folder action needs to be cancelled.
         *
         * @param event player quit event to handle
         */
        @EventHandler
        public void onPlayerQuit(final PlayerQuitEvent event) {
            if (event.getPlayer().getUniqueId().equals(profile.getPlayerUUID())) {
                cancelled = true;
                log.debug("Folder action cancelled due to disconnect of %s.".formatted(profile));
            }
        }

        @Override
        public boolean isCancelled() {
            return cancelled;
        }

        @Override
        public void destroy() {
            PlayerQuitEvent.getHandlerList().unregister(this);
        }
    }
}
