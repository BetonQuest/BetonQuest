package org.betonquest.betonquest.kernel.scheduler;

import org.betonquest.betonquest.api.scheduler.FoliaCompatibility;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests for the {@link SchedulerProviderFactory} selection between the Folia and the Bukkit backend.
 */
@ExtendWith(MockitoExtension.class)
class SchedulerProviderFactoryTest {

    @Mock
    private FoliaCompatibility folia;

    @Mock
    private FoliaCompatibility bukkit;

    @Test
    void detects_folia_by_the_region_class() {
        assertTrue(SchedulerProviderFactory.isFolia(SchedulerProviderFactory.FOLIA_CLASS::equals), "the region class should select Folia");
    }

    @Test
    void does_not_detect_folia_when_the_region_class_is_absent() {
        assertFalse(SchedulerProviderFactory.isFolia(className -> false), "a missing region class should select Bukkit");
    }

    @Test
    void probes_the_folia_class_name_only() {
        final StringBuilder probed = new StringBuilder();
        SchedulerProviderFactory.isFolia(className -> {
            probed.append(className);
            return false;
        });
        assertEquals(SchedulerProviderFactory.FOLIA_CLASS, probed.toString(), "only the Folia class name should be probed");
    }

    @Test
    void uses_the_bukkit_backend_on_non_folia_servers() {
        final AtomicInteger foliaCalls = new AtomicInteger();
        final AtomicInteger bukkitCalls = new AtomicInteger();

        new SchedulerProviderFactory(className -> false,
                () -> {
                    foliaCalls.incrementAndGet();
                    return folia;
                },
                () -> {
                    bukkitCalls.incrementAndGet();
                    return bukkit;
                }).create();

        assertEquals(0, foliaCalls.get(), "the Folia module must not be created on Bukkit");
        assertEquals(1, bukkitCalls.get(), "the Bukkit backend should be created once");
    }

    @Test
    void uses_the_folia_backend_on_folia_servers() {
        final AtomicInteger foliaCalls = new AtomicInteger();
        final AtomicInteger bukkitCalls = new AtomicInteger();

        new SchedulerProviderFactory(SchedulerProviderFactory.FOLIA_CLASS::equals,
                () -> {
                    foliaCalls.incrementAndGet();
                    return folia;
                },
                () -> {
                    bukkitCalls.incrementAndGet();
                    return bukkit;
                }).create();

        assertEquals(1, foliaCalls.get(), "the Folia backend should be created once");
        assertEquals(0, bukkitCalls.get(), "the Bukkit backend must not be created on Folia");
    }
}
