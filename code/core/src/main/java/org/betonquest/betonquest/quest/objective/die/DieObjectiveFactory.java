package org.betonquest.betonquest.quest.objective.die;

import org.betonquest.betonquest.api.QuestException;
import org.betonquest.betonquest.api.instruction.Argument;
import org.betonquest.betonquest.api.instruction.FlagArgument;
import org.betonquest.betonquest.api.instruction.Instruction;
import org.betonquest.betonquest.api.quest.objective.Objective;
import org.betonquest.betonquest.api.quest.objective.ObjectiveFactory;
import org.betonquest.betonquest.api.quest.objective.service.ObjectiveService;
import org.betonquest.betonquest.kernel.scheduler.SchedulerProvider;
import org.bukkit.Location;
import org.bukkit.event.EventPriority;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.event.player.PlayerRespawnEvent;

/**
 * Factory for creating {@link DieObjective} instances from {@link Instruction}s.
 */
public class DieObjectiveFactory implements ObjectiveFactory {

    /**
     * The scheduler provider to schedule the respawn with.
     */
    private final SchedulerProvider schedulerProvider;

    /**
     * Creates a new instance of the DieObjectiveFactory.
     *
     * @param schedulerProvider the scheduler provider to schedule the respawn with
     */
    public DieObjectiveFactory(final SchedulerProvider schedulerProvider) {
        this.schedulerProvider = schedulerProvider;
    }

    @Override
    public Objective parseInstruction(final Instruction instruction, final ObjectiveService service) throws QuestException {
        final FlagArgument<Boolean> cancel = instruction.bool().getFlag("cancel", true);
        final Argument<Location> location = instruction.location().get("respawn").orElse(null);
        final DieObjective objective = new DieObjective(service, schedulerProvider, cancel, location);
        service.request(EntityDeathEvent.class).priority(EventPriority.MONITOR).onlineHandler(objective::onDeath)
                .entity(EntityDeathEvent::getEntity).subscribe(true);
        service.request(PlayerRespawnEvent.class).priority(EventPriority.MONITOR).onlineHandler(objective::onRespawn)
                .player(PlayerRespawnEvent::getPlayer).subscribe(true);
        service.request(EntityDamageEvent.class).priority(EventPriority.HIGH).onlineHandler(objective::onLastDamage)
                .entity(EntityDamageEvent::getEntity).subscribe(true);
        return objective;
    }
}
