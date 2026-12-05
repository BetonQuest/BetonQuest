package org.betonquest.betonquest.api.scheduler;

import org.bukkit.Location;
import org.bukkit.entity.Entity;
import org.jetbrains.annotations.Nullable;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests the inline-or-submit behaviour of the default {@link FoliaCompatibility} helpers.
 */
class FoliaCompatibilityDefaultsTest {

    @Test
    void call_global_runs_inline_on_the_global_thread() {
        final RecordingCompatibility compatibility = new RecordingCompatibility(true, false);

        final CompletableFuture<String> future = compatibility.callGlobal(() -> "value");

        assertTrue(future.isDone(), "the callable should complete inline on the global thread");
        assertEquals(0, compatibility.submitted.size(), "nothing should be submitted when already on the global thread");
    }

    @Test
    void call_global_submits_off_the_global_thread() {
        final RecordingCompatibility compatibility = new RecordingCompatibility(false, false);

        final CompletableFuture<String> future = compatibility.callGlobal(() -> "value");

        assertFalse(future.isDone(), "the callable should not run before the submitted runnable");
        assertEquals(1, compatibility.submitted.size(), "exactly one runnable should be submitted");
    }

    @Test
    void call_location_runs_inline_when_region_is_owned() {
        final RecordingCompatibility compatibility = new RecordingCompatibility(false, true);
        final Location location = mockLocation();

        final CompletableFuture<Integer> future = compatibility.callLocation(location, () -> 42);

        assertTrue(future.isDone(), "the callable should complete inline when the region is owned");
        assertEquals(0, compatibility.submitted.size(), "nothing should be submitted when the region is owned");
    }

    @Test
    void call_failure_completes_the_future_exceptionally() {
        final RecordingCompatibility compatibility = new RecordingCompatibility(true, false);

        final CompletableFuture<Object> future = compatibility.callGlobal(() -> {
            throw new IllegalStateException("boom");
        });

        assertTrue(future.isCompletedExceptionally(), "a throwing callable should fail its future");
        assertEquals(IllegalStateException.class, future.handle((value, error) -> error).join().getClass(),
                "the failure should be the original exception");
    }

    private static Location mockLocation() {
        return new Location(null, 0.0, 0.0, 0.0);
    }

    /**
     * Records submitted runnables instead of scheduling them.
     */
    private static final class RecordingCompatibility implements FoliaCompatibility {

        /**
         * Runnables submitted to a scheduler.
         */
        private final List<Runnable> submitted = new ArrayList<>();

        /**
         * Whether the current thread is the global thread.
         */
        private final boolean global;

        /**
         * Whether the current thread owns the region.
         */
        private final boolean owned;

        private RecordingCompatibility(final boolean global, final boolean owned) {
            this.global = global;
            this.owned = owned;
        }

        @Override
        public ScheduledTaskHandle runGlobal(final Runnable task, final long delayTicks, final long periodTicks) {
            submitted.add(task);
            return ScheduledTaskHandle.noop();
        }

        @Override
        public ScheduledTaskHandle runAsync(final Runnable task, final long delayTicks, final long periodTicks) {
            submitted.add(task);
            return ScheduledTaskHandle.noop();
        }

        @Override
        public ScheduledTaskHandle runEntity(final Entity entity, final Runnable task, @Nullable final Runnable retired,
                                             final long delayTicks, final long periodTicks) {
            submitted.add(task);
            return ScheduledTaskHandle.noop();
        }

        @Override
        public ScheduledTaskHandle runLocation(final Location location, final Runnable task,
                                               final long delayTicks, final long periodTicks) {
            submitted.add(task);
            return ScheduledTaskHandle.noop();
        }

        @Override
        public boolean isGlobalThread() {
            return global;
        }

        @Override
        public boolean isOwnedByCurrentRegion(final Entity entity) {
            return owned;
        }

        @Override
        public boolean isOwnedByCurrentRegion(final Location location) {
            return owned;
        }

        @Override
        public void cancelTasks() {
            // nothing is scheduled by this stub
        }
    }
}
