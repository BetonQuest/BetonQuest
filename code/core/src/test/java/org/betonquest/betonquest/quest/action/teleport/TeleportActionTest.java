package org.betonquest.betonquest.quest.action.teleport;

import org.betonquest.betonquest.api.QuestException;
import org.betonquest.betonquest.api.instruction.Argument;
import org.betonquest.betonquest.api.profile.OnlineProfile;
import org.betonquest.betonquest.api.service.conversation.Conversations;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Tests for {@link TeleportAction}.
 */
@ExtendWith(MockitoExtension.class)
@SuppressWarnings({"PMD.UnitTestAssertionsShouldIncludeMessage", "PMD.UnitTestContainsTooManyAsserts",
        "PMD.SimplifiableTestAssertion"})
class TeleportActionTest {

    @Mock
    private Conversations conversations;

    @Mock
    private Argument<Location> location;

    @Mock
    private OnlineProfile profile;

    @Mock
    private Player player;

    @Mock
    private Location target;

    @Test
    void execute_async_completes_after_a_successful_teleport() throws QuestException {
        final CompletableFuture<Boolean> teleport = new CompletableFuture<>();
        when(profile.getPlayer()).thenReturn(player);
        when(location.getValue(profile)).thenReturn(target);
        when(player.teleportAsync(target)).thenReturn(teleport);

        final CompletableFuture<Void> future = new TeleportAction(conversations, location).executeAsync(profile);

        verify(conversations).cancel(profile);
        assertFalse(future.isDone(), "the action must wait for the teleport");
        teleport.complete(true);
        assertTrue(future.isDone());
        assertNull(future.join());
    }

    @Test
    void execute_async_fails_when_the_teleport_fails() throws QuestException {
        final CompletableFuture<Boolean> teleport = new CompletableFuture<>();
        when(profile.getPlayer()).thenReturn(player);
        when(location.getValue(profile)).thenReturn(target);
        when(player.teleportAsync(target)).thenReturn(teleport);

        final CompletableFuture<Void> future = new TeleportAction(conversations, location).executeAsync(profile);
        teleport.complete(false);

        assertTrue(future.isCompletedExceptionally(), "a refused teleport must not be reported as success");
        final Throwable error = future.handle((result, throwable) -> throwable).join();
        assertTrue(error instanceof CompletionException);
        assertTrue(error.getCause() instanceof QuestException);
        assertEquals("Could not teleport player to '%s'.".formatted(target), error.getCause().getMessage());
    }

    @Test
    void execute_starts_the_teleport_without_waiting() throws QuestException {
        final CompletableFuture<Boolean> teleport = new CompletableFuture<>();
        when(profile.getPlayer()).thenReturn(player);
        when(location.getValue(profile)).thenReturn(target);
        when(player.teleportAsync(target)).thenReturn(teleport);

        new TeleportAction(conversations, location).execute(profile);

        verify(conversations).cancel(profile);
        verify(player).teleportAsync(target);
    }
}
