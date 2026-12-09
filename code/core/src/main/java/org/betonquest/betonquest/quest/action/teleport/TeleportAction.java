package org.betonquest.betonquest.quest.action.teleport;

import org.betonquest.betonquest.api.QuestException;
import org.betonquest.betonquest.api.instruction.Argument;
import org.betonquest.betonquest.api.profile.OnlineProfile;
import org.betonquest.betonquest.api.quest.action.OnlineAction;
import org.betonquest.betonquest.api.service.conversation.Conversations;
import org.bukkit.Location;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;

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
     * Create a new teleport action that teleports the player to the given location.
     *
     * @param conversations     the Conversation API
     * @param location          location to teleport to
     */
    public TeleportAction(final Conversations conversations, final Argument<Location> location) {
        this.conversations = conversations;
        this.location = location;
    }

    /**
     * Starts the teleport without waiting for it.
     * <p>
     * This is the compatibility path for callers that cannot await a future. Use
     * {@link #executeAsync(OnlineProfile)} to observe whether the teleport succeeded.
     *
     * @param profile online profile to teleport
     * @throws QuestException if the target location cannot be resolved
     */
    @Override
    public void execute(final OnlineProfile profile) throws QuestException {
        executeAsync(profile);
    }

    @Override
    public CompletableFuture<Void> executeAsync(final OnlineProfile profile) throws QuestException {
        conversations.cancel(profile);
        final Location playerLocation = location.getValue(profile);
        return profile.getPlayer().teleportAsync(playerLocation).thenAccept(success -> {
            if (!success) {
                throw new CompletionException(new QuestException("Could not teleport player to '%s'.".formatted(playerLocation)));
            }
        });
    }

    @Override
    public boolean isPrimaryThreadEnforced() {
        return true;
    }
}
