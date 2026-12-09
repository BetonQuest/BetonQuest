package org.betonquest.betonquest.compatibility.traincarts.objectives;

import com.bergerkiller.bukkit.tc.events.seat.MemberSeatEnterEvent;
import com.bergerkiller.bukkit.tc.events.seat.MemberSeatExitEvent;
import org.apache.commons.lang3.tuple.Pair;
import org.betonquest.betonquest.api.CountingObjective;
import org.betonquest.betonquest.api.QuestException;
import org.betonquest.betonquest.api.bukkit.event.PlayerObjectiveChangeEvent;
import org.betonquest.betonquest.api.instruction.Argument;
import org.betonquest.betonquest.api.profile.OnlineProfile;
import org.betonquest.betonquest.api.profile.Profile;
import org.betonquest.betonquest.api.quest.objective.ObjectiveState;
import org.betonquest.betonquest.api.quest.objective.service.ObjectiveService;
import org.betonquest.betonquest.api.scheduler.ScheduledTaskHandle;
import org.betonquest.betonquest.compatibility.traincarts.TrainCartsUtils;
import org.betonquest.betonquest.lib.profile.ProfileKeyMap;
import org.betonquest.betonquest.kernel.scheduler.SchedulerProvider;
import org.bukkit.event.player.PlayerQuitEvent;

import java.util.Map;

/**
 * This {@link CountingObjective} is completed when a player rides a train for a certain amount of time.
 * The scripter can specify the train name and the time in seconds the player has to ride the train.
 * If the train name is not specified, the {@link CountingObjective} will be completed when the player rides any train.
 */
public class TrainCartsRideObjective extends CountingObjective {

    /**
     * The conversion factor from milliseconds to seconds.
     */
    private static final long MILLISECONDS_TO_SECONDS = 1000L;

    /**
     * Scheduler used for the ride timer.
     */
    private final SchedulerProvider schedulerProvider;

    /**
     * The {@link Map} that stores the current amount of time the player has ridden the train.
     */
    private final Map<Profile, Pair<Long, ScheduledTaskHandle>> startTimes;

    /**
     * The name of the train, maybe empty.
     */
    private final Argument<String> name;

    /**
     * Creates a new {@link TrainCartsRideObjective} from the given instruction.
     *
     * @param service           the objective service
     * @param schedulerProvider the scheduler used for the ride timer
     * @param targetAmount      the target amount of time in seconds
     * @param name              the name of the train, maybe empty
     * @throws QuestException if the instruction is invalid
     */
    public TrainCartsRideObjective(final ObjectiveService service, final SchedulerProvider schedulerProvider,
                                   final Argument<Number> targetAmount, final Argument<String> name) throws QuestException {
        super(service, targetAmount, null);
        this.schedulerProvider = schedulerProvider;
        this.name = name;
        this.startTimes = new ProfileKeyMap<>(service.getProfileProvider());
    }

    /**
     * Checks if the player enters a train seat.
     * If the train name is not specified in the instruction,
     * the {@link CountingObjective} will be completed when the player rides any train.
     * The measurement is started if the player enters a train seat.
     *
     * @param event         the {@link MemberSeatEnterEvent}.
     * @param onlineProfile the {@link OnlineProfile}.
     * @throws QuestException if argument resolving for the profile fails
     */
    public void onMemberSeatEnter(final MemberSeatEnterEvent event, final OnlineProfile onlineProfile) throws QuestException {
        if (TrainCartsUtils.isValidTrain(name.getValue(onlineProfile),
                event.getMember().getGroup().getProperties().getTrainName())) {
            startCount(onlineProfile);
        }
    }

    /**
     * The {@link MemberSeatExitEvent} is used to stop the time measurement when the player exits the seat.
     *
     * @param event         the {@link MemberSeatExitEvent}.
     * @param onlineProfile the {@link OnlineProfile}.
     */
    public void onMemberSeatExit(final MemberSeatExitEvent event, final OnlineProfile onlineProfile) {
        stopCount(onlineProfile);
    }

    /**
     * Stops the time measurement when the player quits the server.
     *
     * @param event         the {@link PlayerQuitEvent}.
     * @param onlineProfile the {@link OnlineProfile}.
     */
    public void onQuit(final PlayerQuitEvent event, final OnlineProfile onlineProfile) {
        stopCount(onlineProfile);
    }

    @Override
    public void close() {
        while (!startTimes.isEmpty()) {
            startTimes.keySet().iterator().next().getOnlineProfile().ifPresent(this::stopCount);
        }
        super.close();
    }

    /**
     * Called if the objective state changes from active to inactive.
     *
     * @param event   the event
     * @param profile the profile
     */
    public void onStop(final PlayerObjectiveChangeEvent event, final Profile profile) {
        if (event.getPreviousState() == ObjectiveState.ACTIVE) {
            return;
        }
        final Pair<Long, ScheduledTaskHandle> remove = startTimes.remove(profile);
        if (remove != null) {
            remove.getValue().cancel();
        }
    }

    private void startCount(final OnlineProfile onlineProfile) throws QuestException {
        final int ticksToCompletion = getCountingData(onlineProfile).getAmountLeft() * 20;
        final ScheduledTaskHandle handle = schedulerProvider.runTaskForEntity(onlineProfile.getPlayer(),
                () -> stopCount(onlineProfile), () -> { }, ticksToCompletion);

        startTimes.put(onlineProfile, Pair.of(System.currentTimeMillis(), handle));
    }

    private void stopCount(final OnlineProfile onlineProfile) {
        if (!startTimes.containsKey(onlineProfile)) {
            return;
        }
        final Pair<Long, ScheduledTaskHandle> remove = startTimes.remove(onlineProfile);
        remove.getValue().cancel();
        getExceptionHandler().handle(() -> {
            if (!getService().checkConditions(onlineProfile)) {
                return;
            }
            final int ridden = (int) ((System.currentTimeMillis() - remove.getKey()) / MILLISECONDS_TO_SECONDS);
            final CountingData countingData = getCountingData(onlineProfile);
            countingData.add(ridden);
            if (countingData.isComplete()) {
                getService().complete(onlineProfile);
            }
        });
    }
}
