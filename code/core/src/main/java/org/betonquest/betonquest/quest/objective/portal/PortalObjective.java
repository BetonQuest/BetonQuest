package org.betonquest.betonquest.quest.objective.portal;

import org.betonquest.betonquest.api.DefaultObjective;
import org.betonquest.betonquest.api.QuestException;
import org.betonquest.betonquest.api.instruction.Argument;
import org.betonquest.betonquest.api.profile.OnlineProfile;
import org.betonquest.betonquest.api.quest.objective.service.ObjectiveService;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.event.player.PlayerPortalEvent;

import java.util.function.Predicate;

/**
 * Objective for teleporting players through portals.
 */
public class PortalObjective extends DefaultObjective {

    /**
     * The predicate for the entry world.
     */
    private final Argument<Predicate<World>> entryLocation;

    /**
     * The predicate for the exit world.
     */
    private final Argument<Predicate<World>> exitLocation;

    /**
     * Constructor for the PortalObjective class.
     *
     * @param service       the objective service
     * @param entryLocation the argument for the entry world predicate
     * @param exitLocation  the argument for the exit world predicate
     */
    public PortalObjective(final ObjectiveService service, final Argument<Predicate<World>> entryLocation,
                           final Argument<Predicate<World>> exitLocation) {
        super(service);
        this.entryLocation = entryLocation;
        this.exitLocation = exitLocation;
    }

    /**
     * Called when a player exits a portal.
     *
     * @param event   the portal exit event
     * @param profile the profile of the player
     * @throws QuestException if an error occurs while completing the objective
     */
    public void onPortalExit(final PlayerPortalEvent event, final OnlineProfile profile) throws QuestException {
        if (!entryLocation.getValue(profile).test(event.getFrom().getWorld())) {
            return;
        }
        final Location targetLocation = event.getTo();
        if (exitLocation.getValue(profile).test(targetLocation.getWorld())) {
            getService().complete(profile);
        }
    }
}
