package org.betonquest.betonquest.api.quest.action;

import org.betonquest.betonquest.api.QuestException;
import org.betonquest.betonquest.api.profile.Profile;
import org.betonquest.betonquest.api.quest.PrimaryThreadEnforceable;

import java.util.concurrent.CompletableFuture;

/**
 * Interface for quest-actions that are executed for a profile. It represents the player action as described in the
 * BetonQuest user documentation. It does not represent the playerless variant though, see {@link PlayerlessAction}.
 *
 * @since 3.0.0
 */
@FunctionalInterface
public interface PlayerAction extends PrimaryThreadEnforceable {

    /**
     * Executes the action.
     *
     * @param profile the {@link Profile} the action is executed for
     * @throws QuestException when the action execution fails
     * @since 3.0.0
     */
    void execute(Profile profile) throws QuestException;

    /**
     * Executes the action and returns when it is complete.
     * <p>
     * The default is synchronous: it runs {@link #execute(Profile)} and returns a completed future.
     * Implementations doing asynchronous work must override this method and return a future that
     * completes only when the work is done.
     *
     * @param profile the {@link Profile} the action is executed for
     * @return a future completed when the action has finished, or exceptionally if it failed
     * @throws QuestException when the action cannot be started
     * @since 3.4.0
     */
    default CompletableFuture<Void> executeAsync(final Profile profile) throws QuestException {
        execute(profile);
        return CompletableFuture.completedFuture(null);
    }
}
