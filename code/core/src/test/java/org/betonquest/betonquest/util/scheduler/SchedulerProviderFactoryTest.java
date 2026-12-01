package org.betonquest.betonquest.util.scheduler;

import org.bukkit.Server;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitScheduler;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.mockito.Mockito.when;

/**
 * Tests for the {@link SchedulerProviderFactory}.
 */
@ExtendWith(MockitoExtension.class)
class SchedulerProviderFactoryTest {

    @Mock
    private Plugin plugin;

    @Mock
    private Server server;

    @Mock
    private BukkitScheduler scheduler;

    @Test
    void creates_bukkit_provider_on_non_folia_server() {
        when(server.getScheduler()).thenReturn(scheduler);

        final SchedulerProvider provider = new SchedulerProviderFactory(plugin, server).create();

        assertInstanceOf(BukkitSchedulerProvider.class, provider);
    }
}
