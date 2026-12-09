package org.betonquest.betonquest.kernel.scheduler;

import org.betonquest.betonquest.api.scheduler.ScheduledTaskHandle;
import org.bukkit.Bukkit;
import org.bukkit.entity.Entity;
import org.bukkit.plugin.Plugin;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;

/**
 * Tests for the {@link CompatibilitySchedulerProvider}.
 */
@ExtendWith(MockitoExtension.class)
@SuppressWarnings("PMD.UnitTestAssertionsShouldIncludeMessage")
class CompatibilitySchedulerProviderTest {

    @Mock
    private Plugin plugin;

    private BukkitSchedulerMock scheduler;

    private SchedulerProvider provider;

    @BeforeEach
    void setUp() {
        scheduler = new BukkitSchedulerMock();
        provider = new CompatibilitySchedulerProvider(new BukkitSchedulerCompatibility(plugin, scheduler));
    }

    @AfterEach
    void tearDown() {
        scheduler.close();
    }

    @Test
    void run_task_executes_on_next_tick() {
        final AtomicBoolean executed = new AtomicBoolean();
        provider.runTask(() -> executed.set(true));

        assertFalse(executed.get());
        scheduler.performTick();
        assertTrue(executed.get());
    }

    @Test
    void run_task_later_executes_after_delay() {
        final AtomicBoolean executed = new AtomicBoolean();
        provider.runTaskLater(() -> executed.set(true), 2L);

        scheduler.performTick();
        assertFalse(executed.get());
        scheduler.performTick();
        assertTrue(executed.get());
    }

    @Test
    void run_task_timer_executes_every_tick() {
        final AtomicInteger executions = new AtomicInteger();
        provider.runTaskTimer(executions::incrementAndGet, 1L, 1L);

        scheduler.performTicks(3L);
        assertEquals(3, executions.get());
    }

    @Test
    void cancel_prevents_execution() {
        final AtomicBoolean executed = new AtomicBoolean();
        final ScheduledTaskHandle handle = provider.runTaskLater(() -> executed.set(true), 1L);
        handle.cancel();

        scheduler.performTick();
        assertFalse(executed.get());
    }

    @Test
    void cancel_stops_repeating_task() {
        final AtomicInteger executions = new AtomicInteger();
        final ScheduledTaskHandle handle = provider.runTaskTimer(executions::incrementAndGet, 1L, 1L);

        scheduler.performTick();
        handle.cancel();
        scheduler.performTicks(2L);
        assertEquals(1, executions.get());
    }

    @Test
    void run_task_async_executes() {
        final AtomicBoolean executed = new AtomicBoolean();
        provider.runTaskAsync(() -> executed.set(true));

        assertTrue(scheduler.waitAsyncTasksFinished());
        assertTrue(executed.get());
    }

    @Test
    void call_sync_from_non_primary_thread_completes() throws Exception {
        try (MockedStatic<Bukkit> bukkit = mockStatic(Bukkit.class)) {
            bukkit.when(Bukkit::isPrimaryThread).thenReturn(false);
            final CompletableFuture<String> future = provider.callSync(() -> "value");

            assertFalse(future.isDone());
            scheduler.performTick();
            assertEquals("value", future.get(1L, TimeUnit.SECONDS));
        }
    }

    @Test
    void owned_region_check_follows_primary_thread() {
        try (MockedStatic<Bukkit> bukkit = mockStatic(Bukkit.class)) {
            bukkit.when(Bukkit::isPrimaryThread).thenReturn(true);
            assertTrue(provider.isOwnedByCurrentRegion(mock(Entity.class)));
            assertTrue(provider.isPrimaryThread());
        }
    }
}
