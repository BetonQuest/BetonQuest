package org.betonquest.betonquest.quest.objective.portal;

import org.betonquest.betonquest.api.QuestException;
import org.betonquest.betonquest.api.instruction.Argument;
import org.betonquest.betonquest.api.instruction.Instruction;
import org.betonquest.betonquest.api.quest.objective.Objective;
import org.betonquest.betonquest.api.quest.objective.ObjectiveFactory;
import org.betonquest.betonquest.api.quest.objective.service.ObjectiveService;
import org.bukkit.World;
import org.bukkit.event.EventPriority;
import org.bukkit.event.player.PlayerEvent;
import org.bukkit.event.player.PlayerPortalEvent;

import java.util.function.Predicate;

/**
 * Factory for creating {@link PortalObjective} instances.
 */
public class PortalObjectiveFactory implements ObjectiveFactory {

    /**
     * Constructor for the PortalObjectiveFactory class.
     */
    public PortalObjectiveFactory() {
    }

    @Override
    public Objective parseInstruction(final Instruction instruction, final ObjectiveService service) throws QuestException {
        final Argument<Predicate<World>> fromWorld = instruction.world()
                .map(world -> (Predicate<World>) world::equals)
                .get("from", world -> true);
        final Argument<Predicate<World>> toWorld = instruction.world()
                .map(world -> (Predicate<World>) world::equals)
                .get("to", world -> true);
        final PortalObjective portalObjective = new PortalObjective(service, fromWorld, toWorld);
        service.request(PlayerPortalEvent.class)
                .player(PlayerEvent::getPlayer)
                .onlineHandler(portalObjective::onPortalExit)
                .priority(EventPriority.MONITOR)
                .subscribe(true);
        return portalObjective;
    }
}
