package org.betonquest.betonquest.quest.objective.timer;

import org.betonquest.betonquest.api.CountingObjective;
import org.betonquest.betonquest.api.QuestException;
import org.betonquest.betonquest.api.bukkit.event.PlayerObjectiveChangeEvent;
import org.betonquest.betonquest.api.identifier.ActionIdentifier;
import org.betonquest.betonquest.api.instruction.Argument;
import org.betonquest.betonquest.api.profile.OnlineProfile;
import org.betonquest.betonquest.api.profile.Profile;
import org.betonquest.betonquest.api.quest.objective.ObjectiveState;
import org.betonquest.betonquest.api.quest.objective.service.ObjectiveService;
import org.betonquest.betonquest.api.scheduler.ScheduledTaskHandle;
import org.betonquest.betonquest.api.service.action.ActionManager;
import org.betonquest.betonquest.kernel.scheduler.SchedulerProvider;
import org.bukkit.entity.Player;

import java.util.LinkedList;
import java.util.List;
import java.util.Optional;

/**
 * Timer objective that tracks the ingame time when the conditions are fulfilled.
 */
public class TimerObjective extends CountingObjective implements Runnable {

    /**
     * The action manager.
     */
    private final ActionManager actionManager;

    /**
     * Actions to run before the objective is actually removed.
     */
    private final Argument<List<ActionIdentifier>> doneActions;

    /**
     * The resolved interval in seconds.
     */
    private final int interval;

    /**
     * The scheduled task that runs the objective.
     */
    private final ScheduledTaskHandle task;

    /**
     * The scheduler provider used to dispatch per-profile work to the owning region.
     */
    private final SchedulerProvider schedulerProvider;

    /**
     * Constructs a new TrackingObjective.
     *
     * @param service           the objective service.
     * @param targetAmount      the target amount for the objective.
     * @param actionManager     the action manager.
     * @param schedulerProvider the scheduler provider to schedule the timer with.
     * @param name              the name of the objective.
     * @param interval          the interval to check the conditions and progress the objective.
     * @param doneActions       actions to run before the objective is actually removed.
     * @throws QuestException if an error occurs while creating the objective.
     */
    public TimerObjective(final ObjectiveService service, final Argument<Number> targetAmount, final ActionManager actionManager,
                          final SchedulerProvider schedulerProvider, final Argument<String> name,
                          final Argument<Number> interval, final Argument<List<ActionIdentifier>> doneActions) throws QuestException {
        super(service, targetAmount, null);
        this.doneActions = doneActions;
        this.actionManager = actionManager;
        this.interval = interval.getValue(null).intValue();
        this.schedulerProvider = schedulerProvider;
        this.task = schedulerProvider.runTaskTimer(this, this.interval * 20L, this.interval * 20L);
        service.getProperties().setProperty("name", name::getValue);
    }

    @Override
    public void close() {
        task.cancel();
        super.close();
    }

    @Override
    public void run() {
        for (final Profile profile : new LinkedList<>(getService().getData().keySet())) {
            final Optional<Player> player = profile.getOnlineProfile().map(OnlineProfile::getPlayer);
            if (player.isPresent() && !schedulerProvider.isOwnedByCurrentRegion(player.get())) {
                schedulerProvider.runTaskForEntity(player.get(), () -> checkProfile(profile));
            } else {
                checkProfile(profile);
            }
        }
    }

    private void checkProfile(final Profile profile) {
        getExceptionHandler().handle(() -> {
            if (getService().checkConditions(profile)) {
                getCountingData(profile).progress(interval);
                completeIfDoneOrNotify(profile);
            }
        });
    }

    /**
     * Checks if the objective gets completed.
     *
     * @param event   The event to check.
     * @param profile The profile of the player that completed the objective.
     * @throws QuestException if argument resolving for the profile fails
     */
    public void onPlayerObjectiveChange(final PlayerObjectiveChangeEvent event, final Profile profile) throws QuestException {
        if (event.getObjectiveID().equals(getObjectiveID()) && event.getPreviousState() == ObjectiveState.ACTIVE
                && event.getState() == ObjectiveState.COMPLETED) {
            actionManager.run(profile, doneActions.getValue(profile));
        }
    }
}
