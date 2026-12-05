package org.betonquest.betonquest.folia;

import io.papermc.paper.threadedregions.scheduler.AsyncScheduler;
import io.papermc.paper.threadedregions.scheduler.EntityScheduler;
import io.papermc.paper.threadedregions.scheduler.GlobalRegionScheduler;
import io.papermc.paper.threadedregions.scheduler.RegionScheduler;
import io.papermc.paper.threadedregions.scheduler.ScheduledTask;
import org.betonquest.betonquest.api.scheduler.ScheduledTaskHandle;
import org.bukkit.Location;
import org.bukkit.Server;
import org.bukkit.entity.Entity;
import org.bukkit.plugin.Plugin;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Tests that {@link FoliaRegionCompatibility} maps every call onto the matching Folia scheduler without a server.
 */
@ExtendWith(MockitoExtension.class)
@SuppressWarnings("PMD.TooManyMethods")
class FoliaRegionCompatibilityTest {

    @Mock
    private Plugin plugin;

    @Mock
    private Server server;

    @Mock
    private GlobalRegionScheduler globalScheduler;

    @Mock
    private RegionScheduler regionScheduler;

    @Mock
    private AsyncScheduler asyncScheduler;

    @Mock
    private EntityScheduler entityScheduler;

    @Mock
    private Entity entity;

    @Mock
    private Location location;

    @Mock
    private ScheduledTask scheduledTask;

    private FoliaRegionCompatibility compatibility;

    @BeforeEach
    void setUp() {
        lenient().when(server.getGlobalRegionScheduler()).thenReturn(globalScheduler);
        lenient().when(server.getRegionScheduler()).thenReturn(regionScheduler);
        lenient().when(server.getAsyncScheduler()).thenReturn(asyncScheduler);
        compatibility = new FoliaRegionCompatibility(plugin, server);
    }

    @Test
    void run_global_without_delay_uses_the_next_tick() {
        final Runnable task = () -> { };

        compatibility.runGlobal(task, 0, 0);

        verify(globalScheduler).run(eq(plugin), any());
    }

    @Test
    void run_global_with_delay_uses_run_delayed() {
        when(globalScheduler.runDelayed(eq(plugin), any(), eq(5L))).thenReturn(scheduledTask);

        compatibility.runGlobal(() -> { }, 5, 0);

        verify(globalScheduler).runDelayed(eq(plugin), any(), eq(5L));
    }

    @Test
    void run_global_repeating_clamps_the_first_delay_to_one_tick() {
        when(globalScheduler.runAtFixedRate(eq(plugin), any(), eq(1L), eq(10L))).thenReturn(scheduledTask);

        compatibility.runGlobal(() -> { }, 0, 10);

        verify(globalScheduler).runAtFixedRate(eq(plugin), any(), eq(1L), eq(10L));
    }

    @Test
    void run_async_without_delay_uses_run_now() {
        compatibility.runAsync(() -> { }, 0, 0);

        verify(asyncScheduler).runNow(eq(plugin), any());
    }

    @Test
    void run_async_converts_ticks_to_milliseconds() {
        when(asyncScheduler.runDelayed(eq(plugin), any(), anyLong(), eq(TimeUnit.MILLISECONDS)))
                .thenReturn(scheduledTask);

        compatibility.runAsync(() -> { }, 2, 0);

        verify(asyncScheduler).runDelayed(eq(plugin), any(), eq(100L), eq(TimeUnit.MILLISECONDS));
    }

    @Test
    void run_async_repeating_converts_both_timings_to_milliseconds() {
        when(asyncScheduler.runAtFixedRate(eq(plugin), any(), anyLong(), anyLong(), eq(TimeUnit.MILLISECONDS)))
                .thenReturn(scheduledTask);

        compatibility.runAsync(() -> { }, 1, 4);

        verify(asyncScheduler).runAtFixedRate(eq(plugin), any(), eq(50L), eq(200L), eq(TimeUnit.MILLISECONDS));
    }

    @Test
    void run_entity_without_delay_uses_the_entity_scheduler_with_the_retired_task() {
        when(entity.getScheduler()).thenReturn(entityScheduler);
        final Runnable retired = () -> { };
        when(entityScheduler.run(eq(plugin), any(), eq(retired))).thenReturn(scheduledTask);

        compatibility.runEntity(entity, () -> { }, retired, 0, 0);

        verify(entityScheduler).run(eq(plugin), any(), eq(retired));
    }

    @Test
    void run_entity_with_null_retired_task_passes_a_no_op_instead() {
        when(entity.getScheduler()).thenReturn(entityScheduler);
        when(entityScheduler.run(eq(plugin), any(), any())).thenReturn(scheduledTask);

        compatibility.runEntity(entity, () -> { }, null, 0, 0);

        final ArgumentCaptor<Runnable> retired = ArgumentCaptor.forClass(Runnable.class);
        verify(entityScheduler).run(eq(plugin), any(), retired.capture());
        retired.getValue().run();
    }

    @Test
    void run_entity_that_is_already_retired_returns_a_no_op_handle() {
        when(entity.getScheduler()).thenReturn(entityScheduler);
        when(entityScheduler.run(eq(plugin), any(), any())).thenReturn(null);

        final ScheduledTaskHandle handle = compatibility.runEntity(entity, () -> { }, () -> { }, 0, 0);

        handle.cancel();
        verify(scheduledTask, never()).cancel();
    }

    @Test
    void run_entity_repeating_uses_run_at_fixed_rate() {
        when(entity.getScheduler()).thenReturn(entityScheduler);
        when(entityScheduler.runAtFixedRate(eq(plugin), any(), any(), eq(1L), eq(20L))).thenReturn(scheduledTask);

        compatibility.runEntity(entity, () -> { }, () -> { }, 0, 20);

        verify(entityScheduler).runAtFixedRate(eq(plugin), any(), any(), eq(1L), eq(20L));
    }

    @Test
    void run_location_without_delay_executes_on_the_owning_region() {
        final Runnable task = () -> { };

        compatibility.runLocation(location, task, 0, 0);

        verify(regionScheduler).run(eq(plugin), eq(location), any());
    }

    @Test
    void run_location_repeating_runs_at_a_fixed_rate_on_the_owning_region() {
        when(regionScheduler.runAtFixedRate(eq(plugin), eq(location), any(), eq(3L), eq(7L))).thenReturn(scheduledTask);

        compatibility.runLocation(location, () -> { }, 3, 7);

        verify(regionScheduler).runAtFixedRate(eq(plugin), eq(location), any(), eq(3L), eq(7L));
    }

    @Test
    void handle_cancels_the_folia_task() {
        when(globalScheduler.runDelayed(eq(plugin), any(), eq(5L))).thenReturn(scheduledTask);

        final ScheduledTaskHandle handle = compatibility.runGlobal(() -> { }, 5, 0);
        handle.cancel();

        verify(scheduledTask).cancel();
    }

    @Test
    void global_thread_check_uses_the_global_tick_thread() {
        when(server.isGlobalTickThread()).thenReturn(true);

        assertTrue(compatibility.isGlobalThread(), "the server global tick thread should be reported");
    }

    @Test
    void entity_and_location_ownership_follow_the_server_region_check() {
        when(server.isOwnedByCurrentRegion(entity)).thenReturn(true);
        when(server.isOwnedByCurrentRegion(location)).thenReturn(false);

        assertTrue(compatibility.isOwnedByCurrentRegion(entity), "an owned entity should be reported as owned");
        assertFalse(compatibility.isOwnedByCurrentRegion(location), "a foreign location should not be reported as owned");
    }

    @Test
    void cancel_tasks_cancels_global_and_async_tasks_of_this_plugin() {
        compatibility.cancelTasks();

        verify(globalScheduler).cancelTasks(plugin);
        verify(asyncScheduler).cancelTasks(plugin);
    }

    @Test
    void call_global_does_not_touch_the_region_schedulers_when_inline() {
        when(server.isGlobalTickThread()).thenReturn(true);

        assertEquals("inline", compatibility.callGlobal(() -> "inline").join(), "the callable should return its value");

        verify(regionScheduler, never()).execute(any(), any(Location.class), any(Runnable.class));
    }
}
