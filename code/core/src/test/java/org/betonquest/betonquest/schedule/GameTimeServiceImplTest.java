package org.betonquest.betonquest.schedule;

import org.betonquest.betonquest.api.service.schedule.GameTimeChangeListener;
import org.bukkit.Server;
import org.bukkit.World;
import org.bukkit.event.world.TimeSkipEvent;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.PluginManager;
import org.bukkit.scheduler.BukkitScheduler;
import org.bukkit.scheduler.BukkitTask;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Tests for built-in world time, plugin time sources, and time-change events.
 */
class GameTimeServiceImplTest {

    /**
     * Mocked plugin used to create the service.
     */
    private Plugin plugin;

    /**
     * Mocked server used to create the service.
     */
    private Server server;

    /**
     * Service under test.
     */
    private GameTimeServiceImpl gameTimeService;

    /* default */
    GameTimeServiceImplTest() {
    }

    @BeforeEach
    void setUp() {
        plugin = mock(Plugin.class);
        server = mock(Server.class);
        when(plugin.getServer()).thenReturn(server);
        when(server.getPluginManager()).thenReturn(mock(PluginManager.class));
        gameTimeService = new GameTimeServiceImpl(plugin);
    }

    @Test
    void maps_one_thousand_ticks_to_one_calendar_hour() {
        final World world = mock(World.class);
        when(world.getFullTime()).thenReturn(1_000L);

        assertEquals(LocalDateTime.of(0, 1, 1, 1, 0), gameTimeService.getTime("minecraft", world),
                "One thousand world ticks should represent one calendar hour");
    }

    @Test
    void maps_twenty_four_thousand_ticks_to_next_calendar_day() {
        final World world = mock(World.class);
        when(world.getFullTime()).thenReturn(24_000L);

        assertEquals(LocalDateTime.of(0, 1, 2, 0, 0), gameTimeService.getTime("minecraft", world),
                "Twenty-four thousand world ticks should represent one calendar day");
    }

    @Test
    void supports_plugin_time_sources_and_change_events() {
        final World world = mock(World.class);
        when(world.getUID()).thenReturn(UUID.randomUUID());
        final LocalDateTime time = LocalDateTime.of(2030, 4, 5, 6, 7);
        gameTimeService.registerTimeSource("plugin", ignored -> time);
        final GameTimeChangeListener listener = mock(GameTimeChangeListener.class);
        gameTimeService.addTimeChangeListener(listener);

        assertEquals(time, gameTimeService.getTime("plugin", world), "The plugin time source should return its supplied time");
        gameTimeService.notifyTimeChange("plugin", world, time.minusDays(1), time, "plugin");

        verify(listener).onTimeChange("plugin", world, time.minusDays(1), time, "plugin");
    }

    @Test
    void rejects_duplicate_plugin_time_sources() {
        final LocalDateTime time = LocalDateTime.of(2030, 4, 5, 6, 7);
        gameTimeService.registerTimeSource("plugin", ignored -> time);

        assertThrows(IllegalArgumentException.class, () -> gameTimeService.registerTimeSource("plugin", ignored -> time),
                "A time source name must be unique");
    }

    @Test
    void publishes_time_skip_causes() {
        final World world = mock(World.class);
        when(world.getUID()).thenReturn(UUID.randomUUID());
        when(world.getFullTime()).thenReturn(0L, 24_000L);
        when(server.getWorlds()).thenReturn(List.of(world));
        final BukkitScheduler scheduler = mock(BukkitScheduler.class);
        when(server.getScheduler()).thenReturn(scheduler);
        when(scheduler.runTaskTimer(eq(plugin), any(Runnable.class), eq(1L), eq(1L))).thenReturn(mock(BukkitTask.class));
        final GameTimeChangeListener listener = mock(GameTimeChangeListener.class);
        gameTimeService.addTimeChangeListener(listener);

        gameTimeService.start();
        gameTimeService.onTimeSkip(new TimeSkipEvent(world, TimeSkipEvent.SkipReason.COMMAND, 24_000L));
        final ArgumentCaptor<Runnable> taskCaptor = ArgumentCaptor.forClass(Runnable.class);
        verify(scheduler).runTaskTimer(eq(plugin), taskCaptor.capture(), eq(1L), eq(1L));
        taskCaptor.getValue().run();

        verify(listener).onTimeChange("minecraft", world, LocalDateTime.of(0, 1, 1, 0, 0),
                LocalDateTime.of(0, 1, 2, 0, 0), "command");
    }
}
