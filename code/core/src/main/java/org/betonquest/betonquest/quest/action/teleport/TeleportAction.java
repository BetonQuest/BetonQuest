package org.betonquest.betonquest.quest.action.teleport;

import org.betonquest.betonquest.api.QuestException;
import org.betonquest.betonquest.api.instruction.Argument;
import org.betonquest.betonquest.api.profile.OnlineProfile;
import org.betonquest.betonquest.api.quest.action.OnlineAction;
import org.betonquest.betonquest.api.service.conversation.Conversations;
import org.betonquest.betonquest.util.scheduler.SchedulerProvider;
import org.bukkit.Location;

/**
 * Teleports the player to specified location.
 */
public class TeleportAction implements OnlineAction {

    /**
     * Conversation API.
     */
    private final Conversations conversations;

    /**
     * Location to teleport to.
     */
    private final Argument<Location> location;

    /**
     * The scheduler provider to teleport the player with.
     */
    private final SchedulerProvider schedulerProvider;

    /**
     * Create a new teleport action that teleports the player to the given location.
     *
     * @param conversations     the Conversation API
     * @param location          location to teleport to
     * @param schedulerProvider the scheduler provider to teleport the player with
     */
    public TeleportAction(final Conversations conversations, final Argument<Location> location,
                          final SchedulerProvider schedulerProvider) {
        this.conversations = conversations;
        this.location = location;
        this.schedulerProvider = schedulerProvider;
    }

    @Override
    public void execute(final OnlineProfile profile) throws QuestException {
        conversations.cancel(profile);
        final Location playerLocation = location.getValue(profile);
        schedulerProvider.teleportAsync(profile.getPlayer(), playerLocation);
    }

    @Override
    public boolean isPrimaryThreadEnforced() {
        return true;
    }
}
