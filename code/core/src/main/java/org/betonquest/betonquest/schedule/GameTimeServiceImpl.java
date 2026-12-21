package org.betonquest.betonquest.schedule;

import org.betonquest.betonquest.api.service.schedule.GameTimeChangeListener;
import org.betonquest.betonquest.api.service.schedule.GameTimeService;
import org.betonquest.betonquest.api.service.schedule.GameTimeSource;
import org.bukkit.World;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.world.TimeSkipEvent;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitTask;
import org.jetbrains.annotations.Nullable;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Core implementation of the game-time service.
 */
public class GameTimeServiceImpl implements GameTimeService, Listener {

    /**
     * Name of the built-in Minecraft world-time source.
     */
    private static final String MINECRAFT_SOURCE = "minecraft";

    /**
     * Plugin used to query worlds and schedule polling.
     */
    private final Plugin plugin;

    /**
     * Registered world-time sources.
     */
    private final Map<String, GameTimeSource> sources;

    /**
     * Listeners for changes from registered sources.
     */
    private final List<GameTimeChangeListener> listeners;

    /**
     * Last observed time for each world and source.
     */
    private final Map<TimeKey, LocalDateTime> previousTimes;

    /**
     * Causes associated with time changes that have not yet been observed by polling.
     */
    private final Map<TimeKey, String> pendingCauses;

    /**
     * Polling task, or {@code null} when the service is stopped.
     */
    @Nullable
    private BukkitTask task;

    /**
     * Creates the service and registers its Bukkit time-skip listener.
     *
     * @param plugin BetonQuest plugin instance
     */
    public GameTimeServiceImpl(final Plugin plugin) {
        this.plugin = plugin;
        sources = new ConcurrentHashMap<>();
        listeners = new CopyOnWriteArrayList<>();
        previousTimes = new ConcurrentHashMap<>();
        pendingCauses = new ConcurrentHashMap<>();
        sources.put(MINECRAFT_SOURCE, world -> {
            final long fullTime = world.getFullTime();
            final long days = Math.floorDiv(fullTime, 24_000L);
            final long ticks = Math.floorMod(fullTime, 24_000L);
            return LocalDate.of(0, 1, 1).atStartOfDay().plusDays(days).plusNanos(ticks * 3_600_000_000L);
        });
        plugin.getServer().getPluginManager().registerEvents(this, plugin);
    }

    @Override
    public LocalDateTime getTime(final String source, final World world) {
        final GameTimeSource timeSource = sources.get(source);
        if (timeSource == null) {
            throw new IllegalArgumentException("Unknown game time source '%s'".formatted(source));
        }
        return timeSource.getTime(world);
    }

    @Override
    public void registerTimeSource(final String name, final GameTimeSource source) {
        if (sources.putIfAbsent(name, source) != null) {
            throw new IllegalArgumentException("Game time source '%s' is already registered".formatted(name));
        }
    }

    @Override
    public void addTimeChangeListener(final GameTimeChangeListener listener) {
        listeners.add(listener);
    }

    @Override
    public void notifyTimeChange(final String source, final World world, final LocalDateTime previousTime,
                                 final LocalDateTime currentTime, final String cause) {
        if (!sources.containsKey(source)) {
            throw new IllegalArgumentException("Unknown game time source '%s'".formatted(source));
        }
        previousTimes.put(new TimeKey(source, world.getUID()), currentTime);
        listeners.forEach(listener -> listener.onTimeChange(source, world, previousTime, currentTime, cause.toLowerCase(Locale.ROOT)));
    }

    /**
     * Starts polling registered time sources.
     */
    public void start() {
        if (task != null) {
            return;
        }
        for (final World world : plugin.getServer().getWorlds()) {
            for (final Map.Entry<String, GameTimeSource> source : sources.entrySet()) {
                previousTimes.put(new TimeKey(source.getKey(), world.getUID()), source.getValue().getTime(world));
            }
        }
        task = plugin.getServer().getScheduler().runTaskTimer(plugin, this::pollWorldTimes, 1L, 1L);
    }

    /**
     * Stops polling and clears cached world times.
     */
    public void stop() {
        if (task != null) {
            task.cancel();
            task = null;
        }
        previousTimes.clear();
        pendingCauses.clear();
    }

    /**
     * Records the cause of the next observed Minecraft world-time change.
     *
     * @param event Bukkit time-skip event
     */
    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onTimeSkip(final TimeSkipEvent event) {
        final String cause = switch (event.getSkipReason()) {
            case COMMAND -> "command";
            case CUSTOM -> "plugin";
            case NIGHT_SKIP -> "bed";
        };
        pendingCauses.put(new TimeKey(MINECRAFT_SOURCE, event.getWorld().getUID()), cause);
    }

    private void pollWorldTimes() {
        final Set<TimeKey> activeKeys = new HashSet<>();
        for (final World world : plugin.getServer().getWorlds()) {
            for (final Map.Entry<String, GameTimeSource> source : sources.entrySet()) {
                final TimeKey key = new TimeKey(source.getKey(), world.getUID());
                activeKeys.add(key);
                final LocalDateTime currentTime = source.getValue().getTime(world);
                final LocalDateTime previousTime = previousTimes.put(key, currentTime);
                if (previousTime != null && !previousTime.equals(currentTime)) {
                    final String cause = pendingCauses.getOrDefault(key, MINECRAFT_SOURCE.equals(source.getKey()) ? "tick" : "plugin");
                    pendingCauses.remove(key);
                    listeners.forEach(listener -> listener.onTimeChange(source.getKey(), world, previousTime, currentTime, cause));
                }
            }
        }
        previousTimes.keySet().removeIf(key -> !activeKeys.contains(key));
        pendingCauses.keySet().removeIf(key -> !activeKeys.contains(key));
    }

    private record TimeKey(String source, UUID worldId) {

    }
}
