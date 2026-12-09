package org.betonquest.betonquest.api.quest.action;

import org.betonquest.betonquest.api.QuestException;
import org.betonquest.betonquest.api.quest.PrimaryThreadEnforceable;

import java.util.concurrent.CompletableFuture;

/**
 * Interface for playerless quest-actions.
 * It represents the playerless action as described in the BetonQuest user documentation.
 * They may act on all players, only online players, or even no player at all; this is an implementation detail.
 * For the normal action variant see {@link PlayerAction}.
 *
 * @since 3.0.0
 */
@FunctionalInterface
public interface PlayerlessAction extends PrimaryThreadEnforceable {

    /**
     * Executes the playerless action.
     *
     * @throws QuestException when the action execution fails
     * @since 3.0.0
     */
    void execute() throws QuestException;

    /**
     * Executes the playerless action and returns when it is complete.
     * <p>
     * The default is synchronous: it runs {@link #execute()} and returns a completed future.
     * Implementations doing asynchronous work must override this method and return a future that
     * completes only when the work is done.
     *
     * @return a future completed when the action has finished, or exceptionally if it failed
     * @throws QuestException when the action cannot be started
     * @since 3.4.0
     */
    default CompletableFuture<Void> executeAsync() throws QuestException {
        execute();
        return CompletableFuture.completedFuture(null);
    }
}
