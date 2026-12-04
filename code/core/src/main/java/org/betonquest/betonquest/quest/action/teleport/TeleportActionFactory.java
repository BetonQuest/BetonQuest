package org.betonquest.betonquest.quest.action.teleport;

import org.betonquest.betonquest.api.QuestException;
import org.betonquest.betonquest.api.instruction.Argument;
import org.betonquest.betonquest.api.instruction.Instruction;
import org.betonquest.betonquest.api.quest.action.OnlineActionAdapter;
import org.betonquest.betonquest.api.quest.action.PlayerAction;
import org.betonquest.betonquest.api.quest.action.PlayerActionFactory;
import org.betonquest.betonquest.api.service.conversation.Conversations;
import org.betonquest.betonquest.util.scheduler.SchedulerProvider;
import org.bukkit.Location;

/**
 * Factory to create teleport actions from {@link Instruction}s.
 */
public class TeleportActionFactory implements PlayerActionFactory {

    /**
     * Conversation API.
     */
    private final Conversations conversations;

    /**
     * The scheduler provider to teleport the player with.
     */
    private final SchedulerProvider schedulerProvider;

    /**
     * Create the teleport action factory.
     *
     * @param conversations     the Conversation API
     * @param schedulerProvider the scheduler provider to teleport the player with
     */
    public TeleportActionFactory(final Conversations conversations, final SchedulerProvider schedulerProvider) {
        this.conversations = conversations;
        this.schedulerProvider = schedulerProvider;
    }

    @Override
    public PlayerAction parsePlayer(final Instruction instruction) throws QuestException {
        final Argument<Location> location = instruction.location().get();
        return new OnlineActionAdapter(new TeleportAction(conversations, location, schedulerProvider));
    }
}
