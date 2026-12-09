package org.betonquest.betonquest.kernel.scheduler;

import org.betonquest.betonquest.api.scheduler.FoliaCompatibility;
import org.betonquest.betonquest.api.scheduler.ScheduledTaskHandle;
import org.bukkit.Bukkit;
import org.bukkit.entity.Entity;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitScheduler;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.concurrent.CompletableFuture;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.when;

/**
 * Tests that scheduler calls never leave their future pending forever.
 */
@ExtendWith(MockitoExtension.class)
class SchedulerFutureCompletionTest {

    @Test
    void rejected_bukkit_task_completes_the_call_future() {
        try (MockedStatic<Bukkit> bukkit = mockStatic(Bukkit.class)) {
            bukkit.when(Bukkit::isPrimaryThread).thenReturn(false);
            final BukkitScheduler scheduler = mock(BukkitScheduler.class);
            when(scheduler.runTask(any(Plugin.class), any(Runnable.class)))
                    .thenThrow(new IllegalStateException("plugin is disabled"));
            final SchedulerProvider provider = new CompatibilitySchedulerProvider(
                    new BukkitSchedulerCompatibility(mock(Plugin.class), scheduler));

            final CompletableFuture<String> future = provider.callSync(() -> "value");

            assertTrue(future.isCompletedExceptionally(), "a rejected task must not leave the future pending");
        }
    }

    @Test
    void retired_entity_completes_the_call_future() {
        final FoliaCompatibility compatibility = mock(FoliaCompatibility.class, Mockito.CALLS_REAL_METHODS);
        when(compatibility.isOwnedByCurrentRegion(any(Entity.class))).thenReturn(false);
        when(compatibility.runEntity(any(), any(), any(), anyLong(), anyLong())).thenAnswer(invocation -> {
            final Runnable retired = invocation.getArgument(2);
            retired.run();
            return ScheduledTaskHandle.noop();
        });

        final CompletableFuture<String> future = compatibility.callEntity(mock(Entity.class), () -> "value");

        assertTrue(future.isCompletedExceptionally(), "a retired entity must not leave the future pending");
    }
}
