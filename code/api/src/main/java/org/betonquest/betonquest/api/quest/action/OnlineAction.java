package org.betonquest.betonquest.api.quest.action;

import org.betonquest.betonquest.api.QuestException;
import org.betonquest.betonquest.api.profile.OnlineProfile;
import org.betonquest.betonquest.api.quest.PrimaryThreadEnforceable;

import java.util.concurrent.CompletableFuture;

/**
 * Quest action that needs an online profile to function correctly.
 *
 * @since 3.0.0
 */
@FunctionalInterface
public interface OnlineAction extends PrimaryThreadEnforceable {

    /**
     * Execute the action with an online profile.
     *
     * @param profile online profile to run the action with
     * @throws QuestException if the execution of the action fails
     * @since 3.0.0
     */
    void execute(OnlineProfile profile) throws QuestException;

    /**
     * Execute the action with an online profile and return when it is complete.
     * <p>
     * The default is synchronous: it runs {@link #execute(OnlineProfile)} and returns a completed future.
     * Implementations doing asynchronous work, such as teleporting a player, must override this method
     * and return a future that completes only when the work is done.
     *
     * @param profile online profile to run the action with
     * @return a future completed when the action has finished, or exceptionally if it failed
     * @throws QuestException if the action cannot be started
     * @since 3.4.0
     */
    default CompletableFuture<Void> executeAsync(final OnlineProfile profile) throws QuestException {
        execute(profile);
        return CompletableFuture.completedFuture(null);
    }
}
